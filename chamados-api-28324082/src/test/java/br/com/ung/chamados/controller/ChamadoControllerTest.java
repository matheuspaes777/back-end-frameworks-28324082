package br.com.ung.chamados.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Nested;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Testes de integração dos endpoints /api/v1/chamados com MockMvc.
// @Transactional faz cada teste desfazer suas alterações no H2 em memória.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class ChamadoControllerTest {

    private static final String CHAMADO_VALIDO = """
            {"titulo":"Impressora sem conexão","descricao":"Setor financeiro","prioridade":"ALTA"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @Transactional
    class Criar {

        @Test
        void retorna201ComStatusAbertoEId() throws Exception {
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(CHAMADO_VALIDO))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.status").value("ABERTO"))
                    .andExpect(jsonPath("$.prioridade").value("ALTA"))
                    .andExpect(jsonPath("$.dataCriacao").exists());
        }

        @Test
        void ignoraStatusEnviadoPeloCliente() throws Exception {
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"Teste\",\"prioridade\":\"BAIXA\",\"status\":\"FECHADO\"}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value("ABERTO"));
        }

        @Test
        void tituloVazio_retorna400ComCamposInvalidos() throws Exception {
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"\",\"prioridade\":\"ALTA\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Dados inválidos"))
                    .andExpect(jsonPath("$.campos.titulo").value("titulo é obrigatório"));
        }

        @Test
        void semPrioridade_retorna400ComCampoPrioridade() throws Exception {
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"Teste\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.prioridade").value("prioridade é obrigatória"));
        }

        @Test
        void tituloComMaisDe120Caracteres_retorna400() throws Exception {
            String titulo = "x".repeat(121);
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"" + titulo + "\",\"prioridade\":\"BAIXA\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.titulo").exists());
        }

        @Test
        void descricaoComMaisDe1000Caracteres_retorna400() throws Exception {
            String descricao = "x".repeat(1001);
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"Teste\",\"descricao\":\"" + descricao + "\",\"prioridade\":\"BAIXA\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.descricao").exists());
        }

        @Test
        void prioridadeDesconhecida_retorna400() throws Exception {
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"Teste\",\"prioridade\":\"URGENTE\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Corpo da requisição inválido ou valor de enum desconhecido"));
        }

        @Test
        void jsonMalformado_retorna400() throws Exception {
            mockMvc.perform(post("/api/v1/chamados")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @Transactional
    class Listar {

        @Test
        void retorna200ComArrayDeChamados() throws Exception {
            criarChamado();

            mockMvc.perform(get("/api/v1/chamados"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].titulo").value("Impressora sem conexão"));
        }
    }

    @Nested
    class FiltrosEPaginacao {

        @Test
        void filtraPorPrioridade() throws Exception {
            mockMvc.perform(post("/api/v1/chamados").contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"Filtro alta\",\"prioridade\":\"ALTA\"}"))
                    .andExpect(status().isCreated());

            mockMvc.perform(get("/api/v1/chamados").param("prioridade", "ALTA").param("size", "100"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[*].prioridade", everyItem(is("ALTA"))));
        }

        @Test
        void paginacaoRespeitaSize() throws Exception {
            mockMvc.perform(post("/api/v1/chamados").contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"Paginação\",\"prioridade\":\"BAIXA\"}"))
                    .andExpect(status().isCreated());

            mockMvc.perform(get("/api/v1/chamados").param("page", "0").param("size", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(1))
                    .andExpect(jsonPath("$.content.length()").value(1));
        }

        @Test
        void prioridadeDesconhecidaNoFiltro_retorna400() throws Exception {
            mockMvc.perform(get("/api/v1/chamados").param("prioridade", "URGENTE"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @Transactional
    class BuscarPorId {

        @Test
        void quandoExiste_retorna200() throws Exception {
            long id = criarChamado();

            mockMvc.perform(get("/api/v1/chamados/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.descricao").value("Setor financeiro"));
        }

        @Test
        void quandoNaoExiste_retorna404ComDetalhe() throws Exception {
            mockMvc.perform(get("/api/v1/chamados/{id}", 999999L))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("Chamado não encontrado: id 999999"));
        }

        @Test
        void idNaoNumerico_retorna400() throws Exception {
            mockMvc.perform(get("/api/v1/chamados/abc"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @Transactional
    class Atualizar {

        @Test
        void retorna200ESemAlterarStatus() throws Exception {
            long id = criarChamado();

            mockMvc.perform(put("/api/v1/chamados/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"Editado\",\"descricao\":\"Novo\",\"prioridade\":\"BAIXA\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.titulo").value("Editado"))
                    .andExpect(jsonPath("$.prioridade").value("BAIXA"))
                    .andExpect(jsonPath("$.status").value("ABERTO"));
        }

        @Test
        void quandoNaoExiste_retorna404() throws Exception {
            mockMvc.perform(put("/api/v1/chamados/{id}", 999999L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(CHAMADO_VALIDO))
                    .andExpect(status().isNotFound());
        }

        @Test
        void comDadosInvalidos_retorna400() throws Exception {
            long id = criarChamado();

            mockMvc.perform(put("/api/v1/chamados/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"titulo\":\"\",\"prioridade\":\"ALTA\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.titulo").value("titulo é obrigatório"));
        }
    }

    @Nested
    @Transactional
    class Excluir {

        @Test
        void retorna204_eDepoisBuscaRetorna404() throws Exception {
            long id = criarChamado();

            mockMvc.perform(delete("/api/v1/chamados/{id}", id))
                    .andExpect(status().isNoContent());

            mockMvc.perform(get("/api/v1/chamados/{id}", id))
                    .andExpect(status().isNotFound());
        }

        @Test
        void quandoNaoExiste_retorna404() throws Exception {
            mockMvc.perform(delete("/api/v1/chamados/{id}", 999999L))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @Transactional
    class Documentacao {

        @Test
        void openApiEstaDisponivel() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths['/api/v1/chamados']").exists())
                    .andExpect(jsonPath("$.paths['/api/v1/chamados/{id}']").exists());
        }

        @Test
        void swaggerUiRedirecionaParaAInterface() throws Exception {
            mockMvc.perform(get("/swagger-ui.html"))
                    .andExpect(status().is3xxRedirection());
        }
    }

    private long criarChamado() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CHAMADO_VALIDO))
                .andExpect(status().isCreated())
                .andReturn();
        Number id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
