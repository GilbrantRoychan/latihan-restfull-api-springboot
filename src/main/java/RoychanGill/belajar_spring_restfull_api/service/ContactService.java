package RoychanGill.belajar_spring_restfull_api.service;

import RoychanGill.belajar_spring_restfull_api.entity.Contact;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.*;
import RoychanGill.belajar_spring_restfull_api.repository.ContactRepository;
import jdk.jfr.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ContactService {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private  UserService userService;

    @Autowired
    private  ValidationService validationService;

    @Transactional
    public ContactResponse create(User user, CreateContactRequest request){

        validationService.validate(request);

        Contact contact = new Contact();
        contact.setId(UUID.randomUUID().toString());
        contact.setFirstName(request.getFirstName());
        contact.setLastName(request.getLastName());
        contact.setEmail(request.getEmail());
        contact.setPhone(request.getPhone());
        contact.setUser(user);

        // simpan dalam DB
        contactRepository.save(contact);

        // return response dari Contact
        return  toContactResponse(contact);
    }


    // ResponseContactMethod
    private  ContactResponse toContactResponse(Contact contact){
        return  ContactResponse.builder()
                .id(contact.getId())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .email(contact.getEmail())
                .phone(contact.getPhone())
                .build();
    }

    //getContactByID
    @Transactional(readOnly = true)
    public  ContactResponse getContact(User user, String  id){
        Contact contact = contactRepository.findFirstByUserAndId(user, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));

        return  toContactResponse(contact);
    }


    @Transactional
    public  ContactResponse update(User user, String  id, UpdateContactRequest request){
        validationService.validate(request);
        // cari dulu  contact By User and ID

        Contact contact = contactRepository.findFirstByUserAndId(user, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));

        // lakukan set contact
        contact.setFirstName(request.getFirstName());
        contact.setLastName(request.getLastName());
        contact.setEmail(request.getEmail());
        contact.setPhone(request.getPhone());

        // lakukan save contact baru
        contactRepository.save(contact);

        return  toContactResponse(contact);
    }


    @Transactional
    public  void DeleteContact(User user, String  id){
        Contact contact = contactRepository.findFirstByUserAndId(user, id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact NotFound"));
        contactRepository.delete(contact);
    }


    @Transactional(readOnly = true)
    public Page<ContactResponse> search(User user, SearchRequestByExample requestByExample, Pageable page){
        Contact contact = new Contact();
        contact.setLastName(requestByExample.getLastName());
        contact.setFirstName(requestByExample.getFirstName());
        contact.setEmail(requestByExample.getEmail());
        contact.setPhone(requestByExample.getPhone());

        // lalukan matcher
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreCase()
                .withIgnoreNullValues()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING); // untuk pencaraian LIKE;
        Example<Contact> contactExample = Example.of(contact, matcher);

        return contactRepository.findAll(contactExample, page).map(
                this::toContactResponse
        );

    }

}
