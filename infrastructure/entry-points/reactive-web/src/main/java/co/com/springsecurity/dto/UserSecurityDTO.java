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
    @NotBlank(message = "El password no puede estar vacío")
    private String password; //Hay que tener cuidado con atributos sensibles como este cuando se retorne la respuesta desde el API
    @NotEmpty(message = "Los roles no pueden estar vacíos")
    @Size(min = 1, max = 2, message = "Debe haber al menos un rol")
    private List<String> roles;
    @NotEmpty(message = "Las autoridades no pueden estar vacías")
    @Size(min = 1, message = "Debe haber al menos una autoridad")
    private List<String> authorities;
}
