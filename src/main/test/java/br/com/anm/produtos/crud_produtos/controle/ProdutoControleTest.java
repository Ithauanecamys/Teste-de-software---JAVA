package br.com.anm.produtos.crud_produtos.controle;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.anm.produtos.crud_produtos.servico.com.anm.produtos.crud_produtos.modelo.ProdutoModelo;
import br.anm.produtos.crud_produtos.servico.com.anm.produtos.crud_produtos.modelo.RespostaModelo;
import br.anm.produtos.crud_produtos.servico.com.anm.produtos.crud_produtos.servico.ProdutoServico;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProdutoControle.class)
class ProdutoControleTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProdutoServico psMock;

    @Autowired
    private ObjectMapper objectMapper;

    private ProdutoModelo produto;

    @BeforeEach
    void setUp() {
        produto = new ProdutoModelo();
        produto.setCodigo(1L);
        produto.setNome("Notebook");
        produto.setMarca("Dell");
    }

    @Test
    void testGetListar_DeveRetornarOkEListaDeProdutos() throws Exception {
        List<ProdutoModelo> lista = Arrays.asList(produto);
        when(psMock.listar()).thenReturn(lista);
        mockMvc.perform(get("/listar")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome", is("Notebook")));
    }

    @Test
    void testPostCadastrar_ComDadosValidos_DeveRetornarCreated() throws Exception {
        when(psMock.cadastrarAlterar(any(ProdutoModelo.class), eq("cadastrar")))
                .thenReturn(new ResponseEntity<>(produto, HttpStatus.CREATED));

        mockMvc.perform(post("/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.marca", is("Dell")));
    }

    @Test
    void testPutAlterar_ComDadosValidos_DeveRetornarOk() throws Exception {
        when(psMock.cadastrarAlterar(any(ProdutoModelo.class), eq("alterar")))
                .thenReturn(new ResponseEntity<>(produto, HttpStatus.OK));

        mockMvc.perform(put("/alterar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo", is(1)));
    }

    @Test
    void testDeleteRemover_ComCodigoValido_DeveRetornarOk() throws Exception {
        long codigoParaRemover = 1L;
        when(psMock.remover(codigoParaRemover))
                .thenReturn(new ResponseEntity<>(new RespostaModelo(), HttpStatus.OK));

        mockMvc.perform(delete("/remover/" + codigoParaRemover)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
