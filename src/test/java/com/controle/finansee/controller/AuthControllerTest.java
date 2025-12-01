package com.controle.finansee.controller;

import com.controle.finansee.dto.LoginRequestDTO;
import com.controle.finansee.dto.RegisterRequestDTO;
import com.controle.finansee.dto.ResponseDTO;
import com.controle.finansee.infra.security.TokenService;
import com.controle.finansee.model.user.User;
import com.controle.finansee.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private com.controle.finansee.service.UserService userService;

    @InjectMocks
    private AuthController authController;

    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setEmail("teste@email.com");
        user.setPassword("senhaCriptografada");
        user.setName("Usuário Teste");
    }

    @Test
    void deveFazerLoginComSucesso() {
        LoginRequestDTO loginDTO = new LoginRequestDTO("teste@email.com", "1234");

        when(userService.loginUser(loginDTO)).thenReturn(new ResponseDTO("Usuário Teste", "tokenFake123"));

        ResponseEntity<?> resposta = authController.login(loginDTO);

        assertEquals(200, resposta.getStatusCodeValue());
        ResponseDTO corpo = (ResponseDTO) resposta.getBody();
        assertNotNull(corpo);
        assertEquals("Usuário Teste", corpo.name());
        assertEquals("tokenFake123", corpo.token());

        verify(userService).loginUser(loginDTO);
    }

    @Test
    void deveRetornarBadRequestSeSenhaIncorreta() {
        LoginRequestDTO loginDTO = new LoginRequestDTO("teste@email.com", "errada");

        when(userService.loginUser(loginDTO)).thenThrow(new org.springframework.security.authentication.BadCredentialsException("Usuário ou senha inválidos."));

        ResponseEntity<?> resposta = authController.login(loginDTO);

        assertEquals(401, resposta.getStatusCodeValue());
        verify(userService).loginUser(loginDTO);
    }

    @Test
    void deveRegistrarUsuarioComSucesso() {
        RegisterRequestDTO registerDTO = new RegisterRequestDTO("Novo Usuário", "novo@teste.com", "1234");

        when(userService.registerUser(registerDTO)).thenReturn(new ResponseDTO("novo@teste.com", "tokenFake123"));

        ResponseEntity<?> resposta = authController.register(registerDTO);

        assertEquals(200, resposta.getStatusCodeValue());
        ResponseDTO corpo = (ResponseDTO) resposta.getBody();
        assertEquals("novo@teste.com", corpo.name());
        assertEquals("tokenFake123", corpo.token());

        verify(userService).registerUser(registerDTO);
    }


}
