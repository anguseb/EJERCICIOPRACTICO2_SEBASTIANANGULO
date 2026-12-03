package EJERCICIOPRACTICO2.caso2.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nombre;

    @NotBlank(message = "{validacion.requerido}")
    @Email(message = "{validacion.correo}")
    @Size(max = 200)
    @Column(nullable = false, unique = true, length = 200)
    private String email;

    // Se guarda con BCrypt. Puede venir vacía al editar (se conserva la anterior).
    @Column(nullable = false, length = 255)
    private String password;

    private boolean activo = true;

    @ManyToOne
    @JoinColumn(name = "rol_id", nullable = false)
    private Rol rol;
}
