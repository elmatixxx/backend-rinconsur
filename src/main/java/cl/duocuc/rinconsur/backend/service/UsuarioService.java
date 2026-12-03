package cl.duocuc.rinconsur.backend.service;

import cl.duocuc.rinconsur.backend.exception.ConflictException;
import cl.duocuc.rinconsur.backend.exception.ResourceNotFoundException;
import cl.duocuc.rinconsur.backend.exception.UnauthorizedException;
import cl.duocuc.rinconsur.backend.model.Usuario;
import cl.duocuc.rinconsur.backend.repository.TipoUsuarioRepository;
import cl.duocuc.rinconsur.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Lógica de negocio de usuarios: registro, login y CRUD. */
@Service
public class UsuarioService {

    /** Rol asignado cuando la app crea una cuenta sin indicar tipo. */
    public static final int TIPO_OPERADOR = 2;

    private final UsuarioRepository repository;
    private final TipoUsuarioRepository tipoUsuarioRepository;

    public UsuarioService(UsuarioRepository repository, TipoUsuarioRepository tipoUsuarioRepository) {
        this.repository = repository;
        this.tipoUsuarioRepository = tipoUsuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Usuario findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    /** Valida email + contraseña. Si no coinciden lanza 401. */
    @Transactional(readOnly = true)
    public Usuario login(String email, String password) {
        return repository.findByEmailIgnoreCaseAndPassword(email.trim(), password)
                .orElseThrow(() -> new UnauthorizedException("Email o contraseña incorrectos"));
    }

    /** Registra un usuario nuevo (pantalla Crear Cuenta). */
    @Transactional
    public Usuario create(Usuario usuario) {
        usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        if (repository.existsByEmailIgnoreCase(usuario.getEmail())) {
            throw new ConflictException("El email ya está registrado: " + usuario.getEmail());
        }
        if (usuario.getTipoUsuarioId() == null) {
            usuario.setTipoUsuarioId(TIPO_OPERADOR);
        }
        validarTipoUsuario(usuario.getTipoUsuarioId());
        usuario.setId(null);
        usuario.setFechaRegistro(System.currentTimeMillis());
        return repository.save(usuario);
    }

    @Transactional
    public Usuario update(Long id, Usuario data) {
        Usuario usuario = findById(id);
        String email = data.getEmail().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("El email ya está registrado: " + email);
        }
        Integer tipo = data.getTipoUsuarioId() == null ? usuario.getTipoUsuarioId() : data.getTipoUsuarioId();
        validarTipoUsuario(tipo);
        usuario.setNombre(data.getNombre());
        usuario.setEmail(email);
        usuario.setPassword(data.getPassword());
        usuario.setTipoUsuarioId(tipo);
        return repository.save(usuario);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private void validarTipoUsuario(Integer tipoUsuarioId) {
        if (!tipoUsuarioRepository.existsById(tipoUsuarioId)) {
            throw new ResourceNotFoundException("Tipo de usuario no encontrado: " + tipoUsuarioId);
        }
    }
}
