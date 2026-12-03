package EJERCICIOPRACTICO2.caso2.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Formulario de contacto: solo se valida y se confirma en pantalla (no se guarda).
@Data
public class Contacto {

    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 100, message = "{validacion.largo}")
    private String nombre;

    @NotBlank(message = "{validacion.requerido}")
    @Email(message = "{validacion.correo}")
    private String email;

    @NotBlank(message = "{validacion.requerido}")
    @Size(min = 10, max = 1000, message = "{contacto.mensaje.largo}")
    private String mensaje;
}
