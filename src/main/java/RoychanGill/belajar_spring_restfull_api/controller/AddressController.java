package RoychanGill.belajar_spring_restfull_api.controller;

import RoychanGill.belajar_spring_restfull_api.annotations.CheckHeader;
import RoychanGill.belajar_spring_restfull_api.entity.Address;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.AddressResponse;
import RoychanGill.belajar_spring_restfull_api.model.CreateAddressRequest;
import RoychanGill.belajar_spring_restfull_api.model.UpdateAddressRequest;
import RoychanGill.belajar_spring_restfull_api.model.WebResponse;
import RoychanGill.belajar_spring_restfull_api.service.AdressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.print.attribute.standard.Media;
import java.util.List;

@RestController
public class AddressController {

    @Autowired
    private AdressService service;

    @PostMapping(
            path = "/api/contacts/{contact_id}/addresses"
    )
    @CheckHeader
    public WebResponse<AddressResponse> createAddress(User user, @RequestBody CreateAddressRequest request, @PathVariable("contact_id") String contactId){
        request.setContactId(contactId);

        AddressResponse response = service.create(user, request);
        return  WebResponse.<AddressResponse>builder().data(response).build();
    }

    @GetMapping(
            path = "/api/contacts/{contact_id}/addresses/{address_id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public  WebResponse<AddressResponse> getData(User user,@PathVariable("contact_id") String contactId, @PathVariable("address_id") String  addressId){
        AddressResponse data = service.getData(user, contactId, addressId);
        return WebResponse.<AddressResponse>builder().data(data).build();
    }

    @PutMapping(
            path = "/api/contacts/{contact_id}/addresses/{address_id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public  WebResponse<AddressResponse> updateAddress(User user, @PathVariable("contact_id")String  contactId, @PathVariable("address_id") String  addressId, @RequestBody UpdateAddressRequest request){
        AddressResponse updated = service.update(user, contactId, addressId, request);
        return WebResponse.<AddressResponse>builder().data(updated).build();
    }


    @GetMapping(
            path = "/api/contacts/{contact_id}/addresses",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public WebResponse<List<AddressResponse>>getAllAddress(User user,
                                                           @PathVariable("contact_id") String contactId){
        List<AddressResponse> all = service.getAll(user, contactId);
        return  WebResponse.<List<AddressResponse>>builder().data(all).build();
    }

    @DeleteMapping(
            path = "/api/contacts/{contact_id}/addresses/{address_id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public  WebResponse<String > deleteAddress(User user,
                                               @PathVariable("contact_id") String contactId,
                                               @PathVariable("address_id") String  addressId){
        service.delete(user,contactId,addressId);
        return  WebResponse.<String>builder().data("OK").build();
    }
}
