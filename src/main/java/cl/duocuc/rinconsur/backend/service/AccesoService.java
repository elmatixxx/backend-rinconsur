package cl.duocuc.rinconsur.backend.service;

import cl.duocuc.rinconsur.backend.dto.EstadisticasResponse;
import cl.duocuc.rinconsur.backend.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.backend.model.Acceso;
import cl.duocuc.rinconsur.backend.repository.AccesoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de negocio de las muestras de conteo.
 * El controller solo recibe/responde HTTP; las reglas viven aquí (fácil de probar con Mockito).
 */
@Service
public class AccesoService {

    /** Cantidad de accesos físicos de la tienda. */
    public static final int TOTAL_ACCESOS = 4;

    private final AccesoRepository repository;

    public AccesoService(AccesoRepository repository) {
        this.repository = repository;
    }

    /** Lista todas las muestras, o solo compradores / tránsito si viene el filtro. */
    @Transactional(readOnly = true)
    public List<Acceso> findAll(Boolean esComprador) {
        if (esComprador == null) {
            return repository.findAllByOrderByTimestampDesc();
        }
        return repository.findByEsCompradorOrderByTimestampDesc(esComprador);
    }

    @Transactional(readOnly = true)
    public Acceso findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de acceso no encontrado: " + id));
    }

    /** Crea una muestra nueva. Si la app no manda fecha, se usa la hora del servidor. */
    @Transactional
    public Acceso create(Acceso acceso) {
        acceso.setId(null); // evita que un id enviado por el cliente sobrescriba otro registro
        if (acceso.getTimestamp() == null) {
            acceso.setTimestamp(System.currentTimeMillis());
        }
        if (acceso.getNumeroAcompanantes() == null) {
            acceso.setNumeroAcompanantes(0);
        }
        return repository.save(acceso);
    }

    /** Actualiza los datos editables de una muestra existente (pantalla Historial > Editar). */
    @Transactional
    public Acceso update(Long id, Acceso data) {
        Acceso acceso = findById(id);
        acceso.setAccesoId(data.getAccesoId());
        acceso.setEsIngreso(data.getEsIngreso());
        acceso.setEsComprador(data.getEsComprador());
        acceso.setRangoEtario(data.getRangoEtario());
        acceso.setGenero(data.getGenero());
        acceso.setNumeroAcompanantes(data.getNumeroAcompanantes() == null ? 0 : data.getNumeroAcompanantes());
        acceso.setObservaciones(data.getObservaciones());
        return repository.save(acceso);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    /** Calcula los totales para el Dashboard. */
    @Transactional(readOnly = true)
    public EstadisticasResponse estadisticas() {
        long total = repository.count();
        long compradores = repository.countByEsComprador(true);
        long transito = repository.countByEsComprador(false);
        double porcentaje = total == 0 ? 0.0 : Math.round(transito * 1000.0 / total) / 10.0; // 1 decimal

        List<EstadisticasResponse.AccesoStat> porAcceso = new ArrayList<>();
        for (int i = 1; i <= TOTAL_ACCESOS; i++) {
            porAcceso.add(new EstadisticasResponse.AccesoStat(
                    i,
                    repository.countByAccesoId(i),
                    repository.countByAccesoIdAndEsComprador(i, false),
                    repository.countByAccesoIdAndEsComprador(i, true)
            ));
        }
        return new EstadisticasResponse(total, transito, compradores, porcentaje, porAcceso);
    }
}
