package com.exemplo.comercio_virtuam.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;

import com.exemplo.comercio_virtuam.exception.ProdutoExistenteException;
import com.exemplo.comercio_virtuam.exception.ProdutoNaoEncontradoException;
import com.exemplo.comercio_virtuam.exception.EstoqueInsuficienteException;
import com.exemplo.comercio_virtuam.model.ItemVendaRequest;
import com.exemplo.comercio_virtuam.model.Produto;
import com.exemplo.comercio_virtuam.model.VendaResponse;
import com.exemplo.comercio_virtuam.model.ProdutoDestaque;
import com.exemplo.comercio_virtuam.model.TipoProduto;
import com.exemplo.comercio_virtuam.model.ProdutoImportado;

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

    // =========================================================================
    // 6. FUNCIONALIDADE 1 (v1.1) - PRODUTO DESTAQUE E TIPOS
    // =========================================================================

    @Test
    @DisplayName("Cadastro sem informar tipo deve criar produto do tipo NORMAL")
    void deveCadastrarProdutoNormalQuandoTipoNaoInformado() {
        Produto produto = lojaService.cadastrarProduto(201, new BigDecimal("49.90"), null);

        assertEquals(TipoProduto.NORMAL, produto.getTipo());
        assertEquals(0, produto.getEstoque());
    }

    @Test
    @DisplayName("Produto Destaque: ao ser cadastrado deve iniciar com 10 pontos de popularidade")
    void deveCadastrarProdutoDestaqueComDezPontos() {
        Produto produto = lojaService.cadastrarProduto(202, new BigDecimal("99.90"), TipoProduto.DESTAQUE);

        ProdutoDestaque destaque = assertInstanceOf(ProdutoDestaque.class, produto);
        assertEquals(TipoProduto.DESTAQUE, destaque.getTipo());
        assertEquals(10, destaque.getPontuacao());
        assertEquals(0, destaque.getEstoque());
    }

    @Test
    @DisplayName("Produto Destaque: a cada venda ganha 1 ponto para cada 10 unidades vendidas (54 unidades = +5 pontos)")
    void deveAtualizarPontuacaoDoProdutoDestaqueNaVenda() {
        Produto produto = lojaService.cadastrarProduto(203, new BigDecimal("10.00"), TipoProduto.DESTAQUE);
        ProdutoDestaque destaque = assertInstanceOf(ProdutoDestaque.class, produto);
        lojaService.entradaEstoque(203, 100);

        // Venda de 54 unidades => +5 pontos (10 + 5 = 15)
        lojaService.realizarVenda(List.of(new ItemVendaRequest(203, 54)));
        assertEquals(15, destaque.getPontuacao());
        assertEquals(46, lojaService.consultarEstoque(203));

        // Venda de 9 unidades => +0 pontos (continua 15)
        lojaService.realizarVenda(List.of(new ItemVendaRequest(203, 9)));
        assertEquals(15, destaque.getPontuacao());
    }

    // =========================================================================
    // 7. FUNCIONALIDADE 2 (v1.1) - PRODUTO IMPORTADO E REAJUSTE DE PRECO
    // =========================================================================

    @Test
    @DisplayName("Produto Importado: deve cadastrar corretamente com tipo IMPORTADO e estoque zero")
    void deveCadastrarProdutoImportado() {
        Produto produto = lojaService.cadastrarProduto(301, new BigDecimal("200.00"), TipoProduto.IMPORTADO);

        ProdutoImportado importado = assertInstanceOf(ProdutoImportado.class, produto);
        assertEquals(TipoProduto.IMPORTADO, importado.getTipo());
        assertEquals(0, new BigDecimal("200.00").compareTo(importado.getPreco()));
        assertEquals(0, importado.getEstoque());
    }

    @Test
    @DisplayName("Produto Importado: reajuste percentual deve ser aplicado apenas nos produtos importados")
    void deveReajustarPrecoApenasDosProdutosImportados() {
        Produto normal = lojaService.cadastrarProduto(301, new BigDecimal("100.00"), TipoProduto.NORMAL);
        Produto destaque = lojaService.cadastrarProduto(302, new BigDecimal("150.00"), TipoProduto.DESTAQUE);
        Produto importado1 = lojaService.cadastrarProduto(303, new BigDecimal("200.00"), TipoProduto.IMPORTADO);
        Produto importado2 = lojaService.cadastrarProduto(304, new BigDecimal("300.00"), TipoProduto.IMPORTADO);

        List<ProdutoImportado> reajustados = lojaService.reajustarPrecosImportados(new BigDecimal("10.5"));

        // Apenas os 2 produtos importados devem estar na lista retornada
        assertEquals(2, reajustados.size());

        // Precos dos importados reajustados em 10,5%: 200 -> 221.00 e 300 -> 331.50
        assertEquals(0, new BigDecimal("221.00").compareTo(importado1.getPreco()));
        assertEquals(0, new BigDecimal("331.50").compareTo(importado2.getPreco()));

        // Precos dos produtos NORMAL e DESTAQUE nao devem ter sido alterados
        assertEquals(0, new BigDecimal("100.00").compareTo(normal.getPreco()));
        assertEquals(0, new BigDecimal("150.00").compareTo(destaque.getPreco()));
    }
}