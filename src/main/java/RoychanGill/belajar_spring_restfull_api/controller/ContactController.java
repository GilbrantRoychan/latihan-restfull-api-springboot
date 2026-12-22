package RoychanGill.belajar_spring_restfull_api.controller;

import RoychanGill.belajar_spring_restfull_api.annotations.CheckHeader;
import RoychanGill.belajar_spring_restfull_api.entity.Contact;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.*;
import RoychanGill.belajar_spring_restfull_api.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
public class ContactController {

    @Autowired
    private ContactService contactService;

    @PostMapping(
            path = "/api/contacts",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public WebResponse<ContactResponse> createContact(User user, @RequestBody CreateContactRequest request){
        ContactResponse response = contactService.create(user, request);
        return  WebResponse.<ContactResponse>builder().data(response).build();

    }

    @GetMapping(
            path = "/api/contacts/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public  WebResponse<ContactResponse> getContact(User user, @PathVariable String  id){
        ContactResponse contact = contactService.getContact(user, id);

        return  WebResponse.<ContactResponse>builder()
                .data(contact).build();
    }

    @PutMapping(
            path = "/api/contacts/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public  WebResponse<ContactResponse> updateContact(User user, @PathVariable String id, @RequestBody UpdateContactRequest request){

       // request.setId(id);

        ContactResponse response = contactService.update(user, id, request);

        return  WebResponse.<ContactResponse>builder().data(response).build();
    }

    @DeleteMapping(
            path = "/api/contacts/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public WebResponse<String > deleteContact(User user,  @PathVariable String id){
        contactService.DeleteContact(user,id);
        return WebResponse.<String>builder().data("OK").build();
    }


    // search Contact
    @GetMapping(
            path = "/api/contacts",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    WebResponse<Page<ContactResponse>> searchContact(
            User user,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @PageableDefault Pageable page
    ){

        SearchRequestByExample request = SearchRequestByExample.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .build();

        Page<ContactResponse> search = contactService.search(user, request, page);

        return WebResponse.<Page<ContactResponse>>builder().data(search).build();

    }

}
