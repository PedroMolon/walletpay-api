package com.pedromolon.walletpayapi.exceptions;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


public class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new FakeController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void excecaoDeNegocioRetornaStatusCodigoEMensagem() throws Exception {
        mockMvc.perform(get("/fake/saldo-insuficiente"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_BALANCE"))
                .andExpect(jsonPath("$.detail").value("Saldo insuficiente"));
    }

    @Test
    void erroInesperadoRetorna500GenericoSemVazarDetalhes() throws Exception {
        mockMvc.perform(get("/fake/inesperado"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(content().string(not(containsString("segredo interno"))));
    }

    @Test
    void validacaoRetorna400ComOsCamposInvalidos() throws Exception {
        mockMvc.perform(post("/fake/validacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void naoEncontradoRetorna404() throws Exception {
        mockMvc.perform(get("/fake/nao-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Usuário não encontrado"));
    }

    @Test
    void conflitoRetorna409() throws Exception {
        mockMvc.perform(get("/fake/conflito"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_REGISTERED"));
    }

    @RestController
    static class FakeController {

        @GetMapping("/fake/saldo-insuficiente")
        void saldoInsuficiente() {
            throw new InsufficientBalanceException();
        }

        @GetMapping("/fake/inesperado")
        void inesperado() {
            throw new IllegalStateException("segredo interno");
        }

        @GetMapping("/fake/nao-encontrado")
        void naoEncontrado() {
            throw new NotFoundException("USER_NOT_FOUND", "Usuário não encontrado");
        }

        @GetMapping("/fake/conflito")
        void conflito() {
            throw new ConflictException("EMAIL_ALREADY_REGISTERED", "E-mail já cadastrado");
        }

        @PostMapping("/fake/validacao")
        void validacao(@Valid @RequestBody FakeRequest request) {
        }
    }

    record FakeRequest(@NotBlank String name) {
    }

}
