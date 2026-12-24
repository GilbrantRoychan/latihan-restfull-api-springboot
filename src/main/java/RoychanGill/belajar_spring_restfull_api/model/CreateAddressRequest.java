package RoychanGill.belajar_spring_restfull_api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAddressRequest {

    @JsonIgnore
    @NotBlank
    private  String  contactId;

    @Size(max = 255)
    private  String  street;

    @Size(max = 255)
    @NotBlank
    private String country;

    @Size(max = 255)
    private  String city;

    @Size(max = 255)
    private  String postalCode;

    @Size(max = 255)
    private  String  province;
}
