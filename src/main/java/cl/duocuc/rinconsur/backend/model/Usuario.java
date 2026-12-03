package cl.duocuc.rinconsur.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Tabla "usuarios": operadores que usan la app Android.
 * Reemplaza a la antigua entidad Room "usuarios_app".
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /**
     * WRITE_ONLY: la app puede ENVIAR la contraseña, pero el backend nunca la devuelve en el JSON.
     * (Proyecto académico: se guarda sin hash, igual que el ejemplo del curso.)
     */
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    /** FK -> tipo_usuarios.id (por defecto 2 = Operador). */
    @Column(name = "tipo_usuario_id", nullable = false)
    private Integer tipoUsuarioId = 2;

    /** Relación solo para que PostgreSQL cree la llave foránea; no se expone en el JSON. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_usuario_id", insertable = false, updatable = false)
    private TipoUsuario tipoUsuario;

    /** Fecha de creación en milisegundos (epoch), igual que el timestamp que usaba Room. */
    @Column(name = "fecha_registro", nullable = false)
    private Long fechaRegistro;

    public Usuario() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getTipoUsuarioId() { return tipoUsuarioId; }
    public void setTipoUsuarioId(Integer tipoUsuarioId) { this.tipoUsuarioId = tipoUsuarioId; }

    public Long getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Long fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
