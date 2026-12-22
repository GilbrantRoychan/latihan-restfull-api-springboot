package RoychanGill.belajar_spring_restfull_api.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor@Builder
public class CreateContactRequest {

    @NotBlank
    @Size(max = 255)
    private  String  firstName;

    @Size(max = 255)
    private  String  lastName;

    @Size(max = 255)
    @Email
    private  String  email;

    @Size(max = 255)
    private  String  phone;


}
