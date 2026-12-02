package br.com.regulei.backend.auth.controller;
import br.com.regulei.backend.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class AuthControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Autowired
    private UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();


    @Test
    @DisplayName("Deve cadastrar uma nova usuaria com sucesso e retornar 201 Created")
    void deveCadastrarUsuariaComSucesso() throws Exception {
        Map<String, String> payload = Map.of(
                "nome", "Ana Clara",
                "email", "ana.clara@email.com",
                "senha", "senha123"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana.clara@email.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    @DisplayName("Deve bloquear requisicoes POST sem token CSRF com 401 ou 403")
    void deveBloquearPostSemCsrf() throws Exception {
        Map<String, String> payload = Map.of(
                "email", "ana.clara@email.com",
                "senha", "senha123"
        );

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Deve bloquear acesso a /me sem sessao autenticada retornando 401 Unauthorized")
    void deveBloquearAcessoAoMeSemSessao() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve executar ciclo completo: cadastro, login com sessao, leitura de /me e logout")
    void deveExecutarCicloCompletoDeAutenticacao() throws Exception {
        // 1. Cadastro
        Map<String, String> registerPayload = Map.of(
                "nome", "Mariana Silva",
                "email", "mariana@email.com",
                "senha", "segredo123"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerPayload)))
                .andExpect(status().isCreated());

        // 2. Login e captura da sessao HTTP (JSESSIONID)
        Map<String, String> loginPayload = Map.of(
                "email", "mariana@email.com",
                "senha", "segredo123"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("mariana@email.com"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        // 3. Consulta /me usando a sessao criada no login
        mockMvc.perform(get("/api/v1/auth/me")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("mariana@email.com"));

        // 4. Logout invalidando a sessao
        mockMvc.perform(post("/api/v1/auth/logout")
                        .with(csrf())
                        .session(session))
                .andExpect(status().isNoContent());

        // 5. Confirma que a sessao antiga nao acessa mais /me
        mockMvc.perform(get("/api/v1/auth/me")
                        .session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve falhar login com senha incorreta")
    void deveFalharLoginComSenhaIncorreta() throws Exception {
        Map<String, String> registerPayload = Map.of(
                "nome", "Beatriz Costa",
                "email", "beatriz@email.com",
                "senha", "senhaCorreta1"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerPayload)))
                .andExpect(status().isCreated());

        Map<String, String> loginErrado = Map.of(
                "email", "beatriz@email.com",
                "senha", "senhaErrada99"
        );

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginErrado)))
                .andExpect(status().is4xxClientError());
    }
}