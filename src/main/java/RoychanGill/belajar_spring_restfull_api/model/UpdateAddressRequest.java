package RoychanGill.belajar_spring_restfull_api.model;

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
public class UpdateAddressRequest {
    @Size(max = 255)
    private  String  street;

    @Size(max = 255)
    private  String  city;

    @Size(max = 255)
    private  String  province;

    @NotBlank
    private  String  country;

    @Size(max = 255)
    private  String  postalCode;
}
