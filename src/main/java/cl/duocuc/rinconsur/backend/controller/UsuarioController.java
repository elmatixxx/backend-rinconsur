package cl.duocuc.rinconsur.backend.controller;

import cl.duocuc.rinconsur.backend.dto.LoginRequest;
import cl.duocuc.rinconsur.backend.model.Usuario;
import cl.duocuc.rinconsur.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST de usuarios:
 *   GET    /api/usuarios          -> listar
 *   GET    /api/usuarios/{id}     -> ver uno
 *   POST   /api/usuarios          -> registrar (Crear Cuenta)
 *   PUT    /api/usuarios/{id}     -> actualizar
 *   DELETE /api/usuarios/{id}     -> eliminar
 *   POST   /api/usuarios/login    -> iniciar sesión { "email", "password" }
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Usuario> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Usuario getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<Usuario> create(@Valid @RequestBody Usuario usuario) {
        Usuario created = service.create(usuario);
        return ResponseEntity.created(URI.create("/api/usuarios/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Usuario update(@PathVariable Long id, @Valid @RequestBody Usuario usuario) {
        return service.update(id, usuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    /** Devuelve el usuario (sin contraseña) si las credenciales son correctas; si no, 401. */
    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody LoginRequest request) {
        return service.login(request.email(), request.password());
    }
}
