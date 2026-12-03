package EJERCICIOPRACTICO2.caso2.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@Entity
@Table(name = "funcion")
public class Funcion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "{validacion.requerido}")
    @ManyToOne
    @JoinColumn(name = "pelicula_id", nullable = false)
    private Pelicula pelicula;

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String sala;

    // Formato del input HTML datetime-local
    @NotNull(message = "{validacion.requerido}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @NotNull(message = "{validacion.requerido}")
    @DecimalMin(value = "0", message = "{validacion.positivo}")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @NotNull(message = "{validacion.requerido}")
    @Min(value = 1, message = "{validacion.positivo}")
    @Column(nullable = false)
    private Integer capacidad;

    private boolean activa = true;

    // La función ya empezó (o ya pasó)
    public boolean isIniciada() {
        return fechaHora != null && !fechaHora.isAfter(LocalDateTime.now());
    }
}
