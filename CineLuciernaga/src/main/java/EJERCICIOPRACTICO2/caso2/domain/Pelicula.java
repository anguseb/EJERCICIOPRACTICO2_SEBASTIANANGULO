package EJERCICIOPRACTICO2.caso2.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "pelicula")
public class Pelicula implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String genero;

    @NotNull(message = "{validacion.requerido}")
    @Min(value = 1, message = "{validacion.positivo}")
    @Column(name = "duracion_min", nullable = false)
    private Integer duracionMin;

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    private String sinopsis;

    private boolean activa = true;
}
