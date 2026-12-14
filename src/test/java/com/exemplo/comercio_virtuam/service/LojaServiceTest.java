package com.exemplo.comercio_virtuam.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;

import com.exemplo.comercio_virtuam.exception.ProdutoExistenteException;
import com.exemplo.comercio_virtuam.exception.ProdutoNaoEncontradoException;
import com.exemplo.comercio_virtuam.exception.EstoqueInsuficienteException;
import com.exemplo.comercio_virtuam.exception.DadosInvalidosException;
import com.exemplo.comercio_virtuam.model.ItemVendaRequest;
import com.exemplo.comercio_virtuam.model.Produto;
import com.exemplo.comercio_virtuam.model.VendaResponse;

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
    @DisplayName("Venda: produto repetido na lista cuja soma excede o estoque deve falhar com 409 sem alterar estoque")
    void vendaComProdutoRepetidoExcedendoEstoqueDeveRejeitarSemAlterarSaldo() {
        lojaService.cadastrarProduto(123, new BigDecimal("59.90"));
        lojaService.entradaEstoque(123, 8);

        List<ItemVendaRequest> itens = List.of(
            new ItemVendaRequest(123, 5),
            new ItemVendaRequest(123, 5) // Soma = 10 > estoque 8
        );

        EstoqueInsuficienteException ex = assertThrows(EstoqueInsuficienteException.class, () -> {
            lojaService.realizarVenda(itens);
        });

        assertEquals("Estoque insuficiente para o produto 123", ex.getMessage());
        assertEquals(8, lojaService.consultarEstoque(123));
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

    // =========================================================================
    // 6. BUG 2 - VALIDACAO DE VALORES INVALIDOS (400 BAD REQUEST)
    // =========================================================================

    @Test
    @DisplayName("Cadastro de Produto: deve rejeitar preco negativo sem cadastrar produto")
    void deveRejeitarCadastroComPrecoNegativo() {
        assertThrows(DadosInvalidosException.class, () -> {
            lojaService.cadastrarProduto(500, new BigDecimal("-10.00"));
        });

        // Garante que nenhum produto foi cadastrado
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            lojaService.consultarEstoque(500);
        });
    }

    @Test
    @DisplayName("Cadastro de Produto: deve permitir preco igual a zero")
    void devePermitirCadastroComPrecoZero() {
        Produto produto = lojaService.cadastrarProduto(501, BigDecimal.ZERO);

        assertNotNull(produto);
        assertEquals(0, BigDecimal.ZERO.compareTo(produto.getPreco()));
        assertEquals(0, produto.getEstoque());
    }

    @Test
    @DisplayName("Entrada de Estoque: deve rejeitar quantidade zero ou negativa sem alterar estoque")
    void deveRejeitarEntradaComQuantidadeZeroOuNegativa() {
        lojaService.cadastrarProduto(502, new BigDecimal("25.00"));
        lojaService.entradaEstoque(502, 10);

        assertThrows(DadosInvalidosException.class, () -> lojaService.entradaEstoque(502, 0));
        assertThrows(DadosInvalidosException.class, () -> lojaService.entradaEstoque(502, -5));

        assertEquals(10, lojaService.consultarEstoque(502));
    }

    @Test
    @DisplayName("Saida de Estoque: deve rejeitar quantidade zero ou negativa sem alterar estoque")
    void deveRejeitarSaidaComQuantidadeZeroOuNegativa() {
        lojaService.cadastrarProduto(503, new BigDecimal("25.00"));
        lojaService.entradaEstoque(503, 10);

        assertThrows(DadosInvalidosException.class, () -> lojaService.saidaEstoque(503, 0));
        assertThrows(DadosInvalidosException.class, () -> lojaService.saidaEstoque(503, -3));

        assertEquals(10, lojaService.consultarEstoque(503));
    }

    @Test
    @DisplayName("Venda: deve rejeitar item com quantidade zero ou negativa sem alterar estoque de nenhum item")
    void deveRejeitarVendaComQuantidadeZeroOuNegativaSemAlterarEstoque() {
        lojaService.cadastrarProduto(504, new BigDecimal("20.00"));
        lojaService.cadastrarProduto(505, new BigDecimal("30.00"));
        lojaService.entradaEstoque(504, 10);
        lojaService.entradaEstoque(505, 10);

        List<ItemVendaRequest> vendaComZero = List.of(
                new ItemVendaRequest(504, 2),
                new ItemVendaRequest(505, 0)
        );
        assertThrows(DadosInvalidosException.class, () -> lojaService.realizarVenda(vendaComZero));

        List<ItemVendaRequest> vendaComNegativo = List.of(
                new ItemVendaRequest(504, 2),
                new ItemVendaRequest(505, -1)
        );
        assertThrows(DadosInvalidosException.class, () -> lojaService.realizarVenda(vendaComNegativo));

        // Garante que nenhum estoque foi alterado
        assertEquals(10, lojaService.consultarEstoque(504));
        assertEquals(10, lojaService.consultarEstoque(505));
    }
}