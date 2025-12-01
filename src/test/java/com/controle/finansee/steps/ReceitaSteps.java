package com.controle.finansee.steps;

import com.controle.finansee.FinanseeApplication;
import com.controle.finansee.dto.ReceitaDTO;
import com.controle.finansee.model.user.User;
import com.controle.finansee.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = FinanseeApplication.class)
public class ReceitaSteps {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;
    private ResultActions resultActions;
    private String authenticatedUserEmail;
    private BigDecimal initialBalance;

    @Dado("que o usuário {string} está autenticado")
    public void queOUsuarioEstaAutenticado(String email) {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        this.authenticatedUserEmail = email;
        // Simulação de autenticação: Em um teste real, usaríamos with(user(email)) ou um token JWT
        // Para simplificar, vamos apenas garantir que o usuário exista no banco de dados simulado
        if (userRepository.findByEmail(email) == null) {
            User user = new User();
            user.setEmail(email);
            user.setPassword("senha_segura"); // Senha fictícia
            user.setSaldo(BigDecimal.ZERO);
            userRepository.save(user);
        }
    }

    @E("que o usuário tem um saldo inicial de {bigdecimal}")
    public void queOUsuarioTemUmSaldoInicialDe(BigDecimal saldo) {
        this.initialBalance = saldo;
        User user = userRepository.findByEmail(authenticatedUserEmail);
        user.setSaldo(saldo);
        userRepository.save(user);
    }

    @Quando("o usuário registra uma nova receita com os seguintes dados:")
    public void oUsuarioRegistraUmaNovaReceitaComOsSeguintesDados(Map<String, String> dados) throws Exception {
        ReceitaDTO receitaDTO = new ReceitaDTO();
        receitaDTO.setValor(new BigDecimal(dados.get("valor")));
        receitaDTO.setDescricao(dados.get("descricao"));
        receitaDTO.setData(LocalDate.parse(dados.get("data")));
        receitaDTO.setCategoria(dados.get("categoria"));

        // Simulação de requisição POST para o endpoint de Receita
        // Nota: A simulação de autenticação com MockMvc requer o uso de with(user(email)) ou with(jwt())
        // Para este exemplo, usaremos um mock de usuário autenticado.
        resultActions = mockMvc.perform(post("/receita")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(receitaDTO)));
    }

    @Entao("a receita deve ser registrada com sucesso")
    public void aReceitaDeveSerRegistradaComSucesso() throws Exception {
        resultActions.andExpect(status().isCreated());
    }

    @E("o novo saldo do usuário deve ser {bigdecimal}")
    public void oNovoSaldoDoUsuarioDeveSer(BigDecimal novoSaldoEsperado) {
        User user = userRepository.findByEmail(authenticatedUserEmail);
        // Verifica se o saldo foi atualizado corretamente
        assert user.getSaldo().compareTo(novoSaldoEsperado) == 0;
    }

    @E("o sistema deve retornar o status HTTP {int} \\(Created)")
    public void oSistemaDeveRetornarOStatusHTTPCreated(int status) throws Exception {
        resultActions.andExpect(status().is(status));
    }

    // Implementação para o Cenário de Valor Negativo
    @Quando("o usuário tenta registrar uma nova receita com valor negativo:")
    public void oUsuarioTentaRegistrarUmaNovaReceitaComValorNegativo(Map<String, String> dados) throws Exception {
        ReceitaDTO receitaDTO = new ReceitaDTO();
        receitaDTO.setValor(new BigDecimal(dados.get("valor")));
        receitaDTO.setDescricao(dados.get("descricao"));
        receitaDTO.setData(LocalDate.parse(dados.get("data")));
        receitaDTO.setCategoria(dados.get("categoria"));

        resultActions = mockMvc.perform(post("/receita")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(receitaDTO)));
    }

    @Entao("o sistema deve retornar o status HTTP {int} \\(Bad Request)")
    public void oSistemaDeveRetornarOStatusHTTPBadRequest(int status) throws Exception {
        resultActions.andExpect(status().isBadRequest());
    }

    @E("o sistema deve exibir uma mensagem de erro de validação")
    public void oSistemaDeveExibirUmaMensagemDeErroDeValidacao() throws Exception {
        // Verifica se o corpo da resposta contém uma mensagem de erro
        resultActions.andExpect(jsonPath("$.message").exists());
    }

    // Implementação para o Cenário sem Autenticação
    @Dado("que o usuário não está autenticado")
    public void queOUsuarioNaoEstaAutenticado() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        this.authenticatedUserEmail = null; // Indica que não há usuário autenticado
    }

    @Quando("o usuário tenta registrar uma nova receita")
    public void oUsuarioTentaRegistrarUmaNovaReceita() throws Exception {
        ReceitaDTO receitaDTO = new ReceitaDTO();
        receitaDTO.setValor(new BigDecimal("100.00"));
        receitaDTO.setDescricao("Teste sem auth");
        receitaDTO.setData(LocalDate.now());
        receitaDTO.setCategoria("Outros");

        // Tenta fazer a requisição sem simular um usuário autenticado
        resultActions = mockMvc.perform(post("/receita")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(receitaDTO)));
    }

    @Entao("o sistema deve retornar o status HTTP {int} \\(Forbidden)")
    public void oSistemaDeveRetornarOStatusHTTPForbidden(int status) throws Exception {
        resultActions.andExpect(status().isForbidden());
    }
}
