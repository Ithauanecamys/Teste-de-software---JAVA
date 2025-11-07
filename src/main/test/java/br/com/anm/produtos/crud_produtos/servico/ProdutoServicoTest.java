package br.com.anm.produtos.crud_produtos.servico;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import br.anm.produtos.crud_produtos.servico.com.anm.produtos.crud_produtos.modelo.ProdutoModelo;
import br.anm.produtos.crud_produtos.servico.com.anm.produtos.crud_produtos.modelo.RespostaModelo;
import br.anm.produtos.crud_produtos.servico.com.anm.produtos.crud_produtos.repositorio.ProdutoRepositorio;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServicoTest {

    @Mock
    private ProdutoRepositorio prMock;

    @Mock
    private RespostaModelo rmMock;

    @InjectMocks
    private ProdutoServico produtoServico;

    private ProdutoModelo produto;

    @BeforeEach
    void setUp() {
        produto = new ProdutoModelo();
        produto.setCodigo(1L);
        produto.setNome("Notebook");
        produto.setMarca("Dell");
    }

    @Test
    void testListar_DeveRetornarTodosProdutos() {
        ProdutoModelo produto2 = new ProdutoModelo();
        produto2.setCodigo(2L);
        produto2.setNome("Teclado");
        produto2.setMarca("Logitech");
        List<ProdutoModelo> listaProdutos = Arrays.asList(produto, produto2);
        when(prMock.findAll()).thenReturn(listaProdutos);
        Iterable<ProdutoModelo> resultado = produtoServico.listar();
        assertThat(resultado).hasSize(2);
        assertThat(resultado).containsExactly(produto, produto2);
        verify(prMock, times(1)).findAll();
    }

    @Test
    void testCadastrarAlterar_CadastrarComNomeVazio_DeveRetornarBadRequest() {
        produto.setNome("");
        doNothing().when(rmMock).setResposta(anyString());
        ResponseEntity<?> response = produtoServico.cadastrarAlterar(produto, "cadastrar");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(rmMock, times(1)).setResposta("O nome do produto é obrigatório!");
        verify(prMock, never()).save(any(ProdutoModelo.class));
    }

    @Test
    void testCadastrarAlterar_CadastrarComMarcaVazia_DeveRetornarBadRequest() {
        produto.setMarca("");
        doNothing().when(rmMock).setResposta(anyString());
        ResponseEntity<?> response = produtoServico.cadastrarAlterar(produto, "cadastrar");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(rmMock, times(1)).setResposta("A marca do produto é obrigatório!");
        verify(prMock, never()).save(any(ProdutoModelo.class));
    }

    @Test
    void testCadastrarAlterar_CadastrarComDadosValidos_DeveRetornarCreated() {
        when(prMock.save(any(ProdutoModelo.class))).thenReturn(produto);
        ResponseEntity<?> response = produtoServico.cadastrarAlterar(produto, "cadastrar");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(produto);
        verify(prMock, times(1)).save(produto);
    }

    @Test
    void testCadastrarAlterar_AlterarComDadosValidos_DeveRetornarOk() {
        when(prMock.save(any(ProdutoModelo.class))).thenReturn(produto);
        ResponseEntity<?> response = produtoServico.cadastrarAlterar(produto, "alterar");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(produto);
        verify(prMock, times(1)).save(produto);
    }

    @Test
    void testRemover_ComCodigoValido_DeveRetornarOkEMensagem() {
        long codigoParaRemover = 1L;
        doNothing().when(prMock).deleteById(codigoParaRemover);
        doNothing().when(rmMock).setResposta(anyString());
        ResponseEntity<RespostaModelo> response = produtoServico.remover(codigoParaRemover);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(prMock, times(1)).deleteById(codigoParaRemover);
        verify(rmMock, times(1)).setResposta("O produto foi removido com sucesso!");
    }
}
