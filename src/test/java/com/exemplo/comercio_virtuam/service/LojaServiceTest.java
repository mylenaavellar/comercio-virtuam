package com.exemplo.comercio_virtuam.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.exemplo.comercio_virtuam.exception.ProdutoExistenteException;
import com.exemplo.comercio_virtuam.exception.ProdutoNaoEncontradoException;
import com.exemplo.comercio_virtuam.model.ItemVendaRequest;
import com.exemplo.comercio_virtuam.model.Produto;
import com.exemplo.comercio_virtuam.model.VendaResponse;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.exemplo.comercio_virtuam.exception.EstoqueInsuficienteException;

class LojaServiceTest {

    private LojaService lojaService;

    @BeforeEach
    void setUp() {
        lojaService = new LojaService();
    }

    // =========================================================================
    // 1. CADASTRAR PRODUTO
    // =========================================================================

    @Test
    @DisplayName("Cadastrar Produto: deve criar produto com codigo, preco informados e estoque igual a zero")
    void deveCadastrarProdutoComEstoqueInicialZero() {
        Produto produto = lojaService.cadastrarProduto(123, new BigDecimal("59.90"));

        assertNotNull(produto);
        assertEquals(123, produto.getCodigo());
        assertEquals(0, new BigDecimal("59.90").compareTo(produto.getPreco()));
        assertEquals(0, produto.getEstoque());
    }

    @Test
    @DisplayName("Cadastrar Produto: deve rejeitar codigo ja cadastrado")
    void deveRejeitarCadastroDeCodigoJaExistente() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));

        assertThrows(ProdutoExistenteException.class, () -> {
            lojaService.cadastrarProduto(123, new BigDecimal("99.90"));
        });
    }

    // =========================================================================
    // 2. CONSULTAR ESTOQUE
    // =========================================================================

    @Test
    @DisplayName("Consultar Estoque: deve retornar o estoque correto")
    void deveConsultarEstoqueCorretamente() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));
        lojaService.entradaEstoque(123, 15);

        Integer estoque = lojaService.consultarEstoque(123);

        assertEquals(15, estoque);
    }

    @Test
    @DisplayName("Consultar Estoque: deve lancar erro para produto inexistente")
    void deveLancarErroAoConsultarEstoqueDeProdutoInexistente() {
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            lojaService.consultarEstoque(999);
        });
    }

    // =========================================================================
    // 3. ENTRADA DE ESTOQUE
    // =========================================================================

    @Test
    @DisplayName("Entrada de Estoque: caso normal deve acrescentar quantidade ao estoque")
    void deveRealizarEntradaDeEstoqueCorretamente() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));

        lojaService.entradaEstoque(123, 10);
        Produto produtoAtualizado = lojaService.entradaEstoque(123, 15);

        assertEquals(25, produtoAtualizado.getEstoque());
        assertEquals(25, lojaService.consultarEstoque(123));
    }

    @Test
    @DisplayName("Entrada de Estoque: deve lancar erro para produto inexistente")
    void deveLancarErroNaEntradaDeEstoqueParaProdutoInexistente() {
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            lojaService.entradaEstoque(999, 10);
        });
    }

    // =========================================================================
    // 4. SAIDA DE ESTOQUE
    // =========================================================================

    @Test
    @DisplayName("Saida de Estoque: caso normal deve subtrair quantidade do estoque")
    void deveRealizarSaidaDeEstoqueCasoNormal() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));
        lojaService.entradaEstoque(123, 15);

        Produto produtoAtualizado = lojaService.saidaEstoque(123, 10);

        assertEquals(5, produtoAtualizado.getEstoque());
        assertEquals(5, lojaService.consultarEstoque(123));
    }

    @Test
    @DisplayName("Saida de Estoque: deve lancar erro para produto inexistente")
    void deveLancarErroNaSaidaDeEstoqueParaProdutoInexistente() {
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            lojaService.saidaEstoque(999, 5);
        });
    }

    @Test
    @DisplayName("Saida de Estoque: deve rejeitar saida maior que o estoque sem alterar o saldo")
    void deveRejeitarSaidaMaiorQueEstoqueSemAlterarSaldo() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));
        lojaService.entradaEstoque(123, 5);

        EstoqueInsuficienteException ex = assertThrows(EstoqueInsuficienteException.class, () -> {
            lojaService.saidaEstoque(123, 8);
        });

        assertEquals("Estoque insuficiente para o produto 123", ex.getMessage());
        assertEquals(5, lojaService.consultarEstoque(123));
    }

    // =========================================================================
    // 5. VENDA
    // =========================================================================

    @Test
    @DisplayName("Venda: deve realizar baixa do estoque de todos os itens e calcular o total corretamente")
    void deveRealizarVendaBaixandoEstoqueECalculandoTotalCorretamente() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));
        lojaService.cadastrarProduto(456, new BigDecimal("69.90"));
        lojaService.entradaEstoque(123, 15);
        lojaService.entradaEstoque(456, 8);

        List<ItemVendaRequest> itens = List.of(
                new ItemVendaRequest(123, 2),
                new ItemVendaRequest(456, 1)
        );

        VendaResponse resposta = lojaService.realizarVenda(itens);

        assertNotNull(resposta);
        assertEquals(0, new BigDecimal("189.70").compareTo(resposta.getTotal()));
        assertEquals(13, lojaService.consultarEstoque(123));
        assertEquals(7, lojaService.consultarEstoque(456));
    }

    @Test
    @DisplayName("Venda: venda com produto inexistente nao deve alterar o estoque de nenhum item")
    void vendaComProdutoInexistenteNaoDeveAlterarEstoqueDeNenhumItem() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));
        lojaService.entradaEstoque(123, 15);

        List<ItemVendaRequest> itens = List.of(
                new ItemVendaRequest(123, 2),
                new ItemVendaRequest(999, 1) // Produto 999 nao existe
        );

        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            lojaService.realizarVenda(itens);
        });

        // Garante que o estoque do produto 123 permaneceu intacto (15)
        assertEquals(15, lojaService.consultarEstoque(123));
    }

     @Test
    @DisplayName("Venda: deve rejeitar venda com estoque insuficiente sem alterar o estoque de nenhum item")
    void vendaComEstoqueInsuficienteNaoDeveAlterarEstoqueDeNenhumItem() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));
        lojaService.cadastrarProduto(456, new BigDecimal("69.90"));
        lojaService.entradaEstoque(123, 10);
        lojaService.entradaEstoque(456, 2);

        List<ItemVendaRequest> itens = List.of(
                new ItemVendaRequest(123, 3),
                new ItemVendaRequest(456, 5) // Estoque insuficiente (apenas 2 disponiveis)
        );

        EstoqueInsuficienteException ex = assertThrows(EstoqueInsuficienteException.class, () -> {
            lojaService.realizarVenda(itens);
        });

        assertEquals("Estoque insuficiente para o produto 456", ex.getMessage());
        assertEquals(10, lojaService.consultarEstoque(123));
        assertEquals(2, lojaService.consultarEstoque(456));
    }
}