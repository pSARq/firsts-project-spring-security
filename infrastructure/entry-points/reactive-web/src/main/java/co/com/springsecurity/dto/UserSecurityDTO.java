package co.com.springsecurity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserSecurityDTO {
    private String id;
    @NotBlank(message = "El username no puede estar vacío")
    private String username;

    // WRITE_ONLY: esta anotación hace que el campo solo se acepte en el request (deserialización)
    // y NUNCA se incluya en la respuesta (serialización). Esto evita filtrar la contraseña accidentalmente.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "El password no puede estar vacío")
    private String password;

    // Lista de IDs de roles a asignar al usuario
    @NotEmpty(message = "Los roles no pueden estar vacíos")
    @Size(min = 1, max = 2, message = "Debe haber al menos un rol y máximo dos")
    private List<String> roleIds;
}
