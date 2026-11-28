package mx.edu.backendacademico.dto;

// Define exclusivamente los campos que el cliente puede enviar al crear.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record CrearAlumnoRequest(
        @NotBlank @Size(max = 30)
        @Pattern(regexp = CrearAlumnoRequest.SIN_ESPACIOS_INTERNOS,
                message = "La matrícula no debe contener espacios internos")
        String matricula,
        @NotBlank @Size(min = 3, max = 120) String nombre,
        @NotBlank @Email @Size(max = 160) String correo
) {
    // Espacios solo en los extremos (los que strip() elimina); al centro, ninguno.
    static final String SIN_ESPACIOS_INTERNOS =
            "\\p{javaWhitespace}*[^\\p{javaWhitespace}\\p{Z}]*\\p{javaWhitespace}*";
}