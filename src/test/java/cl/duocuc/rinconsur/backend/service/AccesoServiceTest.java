package cl.duocuc.rinconsur.backend.service;

import cl.duocuc.rinconsur.backend.dto.EstadisticasResponse;
import cl.duocuc.rinconsur.backend.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.backend.model.Acceso;
import cl.duocuc.rinconsur.backend.repository.AccesoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de AccesoService.
 * @Mock crea un repositorio FALSO (no toca Supabase) y @InjectMocks lo inyecta en el service.
 * Patrón de cada test: Arrange (preparar) -> Act (ejecutar) -> Assert (verificar).
 */
@ExtendWith(MockitoExtension.class)
class AccesoServiceTest {

    @Mock
    private AccesoRepository repository;

    @InjectMocks
    private AccesoService service;

    private Acceso nuevoAcceso() {
        Acceso a = new Acceso();
        a.setAccesoId(2);
        a.setEsIngreso(true);
        a.setEsComprador(false);
        a.setRangoEtario("Joven (<25)");
        a.setGenero("Mujer");
        return a;
    }

    @Test
    @DisplayName("create: asigna fecha y acompañantes por defecto y limpia el id")
    void create_asignaValoresPorDefecto() {
        // Arrange
        Acceso entrada = nuevoAcceso();
        entrada.setId(99L);                 // el cliente intenta forzar un id
        entrada.setNumeroAcompanantes(null);
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Acceso guardado = service.create(entrada);

        // Assert
        assertThat(guardado.getId()).isNull();
        assertThat(guardado.getTimestamp()).isNotNull().isPositive();
        assertThat(guardado.getNumeroAcompanantes()).isZero();
        verify(repository).save(entrada);
    }

    @Test
    @DisplayName("create: respeta la fecha enviada por la app")
    void create_respetaTimestampEnviado() {
        Acceso entrada = nuevoAcceso();
        entrada.setTimestamp(1_700_000_000_000L);
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        Acceso guardado = service.create(entrada);

        assertThat(guardado.getTimestamp()).isEqualTo(1_700_000_000_000L);
    }

    @Test
    @DisplayName("findAll sin filtro usa el listado completo ordenado")
    void findAll_sinFiltro() {
        when(repository.findAllByOrderByTimestampDesc()).thenReturn(List.of(nuevoAcceso(), nuevoAcceso()));

        List<Acceso> resultado = service.findAll(null);

        assertThat(resultado).hasSize(2);
        verify(repository, never()).findByEsCompradorOrderByTimestampDesc(any());
    }

    @Test
    @DisplayName("findAll con filtro consulta solo compradores")
    void findAll_conFiltroComprador() {
        when(repository.findByEsCompradorOrderByTimestampDesc(true)).thenReturn(List.of());

        service.findAll(true);

        verify(repository).findByEsCompradorOrderByTimestampDesc(true);
        verify(repository, never()).findAllByOrderByTimestampDesc();
    }

    @Test
    @DisplayName("findById lanza 404 si el registro no existe")
    void findById_noExiste_lanzaExcepcion() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("5");
    }

    @Test
    @DisplayName("update modifica los campos del registro existente")
    void update_modificaCampos() {
        Acceso existente = nuevoAcceso();
        existente.setId(1L);
        existente.setTimestamp(123L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Acceso.class))).thenAnswer(inv -> inv.getArgument(0));

        Acceso cambios = nuevoAcceso();
        cambios.setEsComprador(true);
        cambios.setNumeroAcompanantes(3);
        cambios.setObservaciones("Compró en caja 2");

        Acceso actualizado = service.update(1L, cambios);

        assertThat(actualizado.getEsComprador()).isTrue();
        assertThat(actualizado.getNumeroAcompanantes()).isEqualTo(3);
        assertThat(actualizado.getObservaciones()).isEqualTo("Compró en caja 2");
        assertThat(actualizado.getTimestamp()).isEqualTo(123L); // la fecha original no cambia
    }

    @Test
    @DisplayName("delete elimina un registro existente")
    void delete_existente() {
        Acceso existente = nuevoAcceso();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.delete(1L);

        verify(repository).delete(existente);
    }

    @Test
    @DisplayName("estadisticas calcula totales y porcentaje de tránsito")
    void estadisticas_calculaTotales() {
        when(repository.count()).thenReturn(10L);
        when(repository.countByEsComprador(true)).thenReturn(4L);
        when(repository.countByEsComprador(false)).thenReturn(6L);
        when(repository.countByAccesoId(anyInt())).thenReturn(0L);
        when(repository.countByAccesoIdAndEsComprador(anyInt(), any())).thenReturn(0L);

        EstadisticasResponse stats = service.estadisticas();

        assertThat(stats.total()).isEqualTo(10);
        assertThat(stats.compradores()).isEqualTo(4);
        assertThat(stats.transito()).isEqualTo(6);
        assertThat(stats.porcentajeTransito()).isEqualTo(60.0);
        assertThat(stats.porAcceso()).hasSize(AccesoService.TOTAL_ACCESOS);
    }

    @Test
    @DisplayName("estadisticas sin datos devuelve 0% (no divide por cero)")
    void estadisticas_sinDatos() {
        when(repository.count()).thenReturn(0L);

        EstadisticasResponse stats = service.estadisticas();

        assertThat(stats.total()).isZero();
        assertThat(stats.porcentajeTransito()).isZero();
    }
}
