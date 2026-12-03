package cl.duocuc.rinconsur.backend.controller;

import cl.duocuc.rinconsur.backend.exception.UnauthorizedException;
import cl.duocuc.rinconsur.backend.model.Usuario;
import cl.duocuc.rinconsur.backend.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas del login y registro vía MockMvc. */
@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService service;

    @Test
    @DisplayName("POST /login correcto responde 200 y NO devuelve la contraseña")
    void login_ok() throws Exception {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Admin");
        u.setEmail("admin@rinconsur.cl");
        u.setPassword("admin123");
        when(service.login("admin@rinconsur.cl", "admin123")).thenReturn(u);

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@rinconsur.cl\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@rinconsur.cl"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /login incorrecto responde 401")
    void login_incorrecto() throws Exception {
        when(service.login(any(), any())).thenThrow(new UnauthorizedException("Email o contraseña incorrectos"));

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"x@x.cl\",\"password\":\"malo\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email o contraseña incorrectos"));
    }

    @Test
    @DisplayName("POST /api/usuarios con email inválido responde 400")
    void registro_emailInvalido() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"no-es-email\",\"password\":\"123456\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }
}
