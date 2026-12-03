package cl.duocuc.rinconsur.backend.service;

import cl.duocuc.rinconsur.backend.exception.ConflictException;
import cl.duocuc.rinconsur.backend.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.backend.exception.UnauthorizedException;
import cl.duocuc.rinconsur.backend.model.Usuario;
import cl.duocuc.rinconsur.backend.repository.TipoUsuarioRepository;
import cl.duocuc.rinconsur.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas unitarias de UsuarioService (registro y login) con Mockito. */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private TipoUsuarioRepository tipoUsuarioRepository;

    @InjectMocks
    private UsuarioService service;

    private Usuario usuario(String email) {
        Usuario u = new Usuario();
        u.setNombre("Juan Pérez");
        u.setEmail(email);
        u.setPassword("123456");
        return u;
    }

    @Test
    @DisplayName("login correcto devuelve el usuario")
    void login_credencialesCorrectas() {
        Usuario guardado = usuario("juan@rinconsur.cl");
        when(repository.findByEmailIgnoreCaseAndPassword("juan@rinconsur.cl", "123456"))
                .thenReturn(Optional.of(guardado));

        Usuario resultado = service.login("juan@rinconsur.cl", "123456");

        assertThat(resultado.getNombre()).isEqualTo("Juan Pérez");
    }

    @Test
    @DisplayName("login incorrecto lanza 401")
    void login_credencialesIncorrectas() {
        when(repository.findByEmailIgnoreCaseAndPassword(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login("juan@rinconsur.cl", "malo"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    @DisplayName("create normaliza el email, asigna rol Operador y fecha")
    void create_valoresPorDefecto() {
        Usuario nuevo = usuario("  Juan@RinconSur.CL ");
        nuevo.setTipoUsuarioId(null);
        when(repository.existsByEmailIgnoreCase("juan@rinconsur.cl")).thenReturn(false);
        when(tipoUsuarioRepository.existsById(UsuarioService.TIPO_OPERADOR)).thenReturn(true);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario creado = service.create(nuevo);

        assertThat(creado.getEmail()).isEqualTo("juan@rinconsur.cl");
        assertThat(creado.getTipoUsuarioId()).isEqualTo(UsuarioService.TIPO_OPERADOR);
        assertThat(creado.getFechaRegistro()).isNotNull();
    }

    @Test
    @DisplayName("create con email repetido lanza 409 y no guarda")
    void create_emailDuplicado() {
        when(repository.existsByEmailIgnoreCase("juan@rinconsur.cl")).thenReturn(true);

        assertThatThrownBy(() -> service.create(usuario("juan@rinconsur.cl")))
                .isInstanceOf(ConflictException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create con tipo de usuario inexistente lanza 404")
    void create_tipoInexistente() {
        Usuario nuevo = usuario("ana@rinconsur.cl");
        nuevo.setTipoUsuarioId(77);
        when(repository.existsByEmailIgnoreCase(any())).thenReturn(false);
        when(tipoUsuarioRepository.existsById(77)).thenReturn(false);

        assertThatThrownBy(() -> service.create(nuevo))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
