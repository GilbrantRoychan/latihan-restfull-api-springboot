package RoychanGill.belajar_spring_restfull_api.service;

import RoychanGill.belajar_spring_restfull_api.entity.Address;
import RoychanGill.belajar_spring_restfull_api.entity.Contact;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.AddressResponse;
import RoychanGill.belajar_spring_restfull_api.model.CreateAddressRequest;
import RoychanGill.belajar_spring_restfull_api.model.UpdateAddressRequest;
import RoychanGill.belajar_spring_restfull_api.repository.AddressRepository;
import RoychanGill.belajar_spring_restfull_api.repository.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdressService {


    private final AddressRepository addressRepository;
    private  final ContactRepository contactRepository;
    private  final  ValidationService validationService;

    private AddressResponse toResponse(Address request){
        return  AddressResponse.builder()
                .id(request.getId())
                .street(request.getStreet())
                .city(request.getCity())
                .province(request.getProvince())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .build();
    }


    public  AddressResponse create(User user, CreateAddressRequest request){
        validationService.validate(request);

        // cari berdasarkan IdContact
        Contact contact = contactRepository.findById(request.getContactId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));

        Address address = new Address();
        address.setId(UUID.randomUUID().toString());
        address.setContact(contact);
        address.setCity(request.getContactId());
        address.setCountry(request.getCountry());
        address.setStreet(request.getStreet());
        address.setProvince(request.getProvince());
        address.setPostalCode(request.getPostalCode());


        // lakukan save ke DB
        addressRepository.save(address);

        return  toResponse(address);
    }

    @Transactional(readOnly = true)
    public  AddressResponse getData(User user, String  contactId, String  addressId){
        Contact contact = contactRepository.findFirstByUserAndId(user, contactId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));

        Address address = addressRepository.findFirstByContactAndId(contact, addressId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "address not found"));

        return  toResponse(address);
    }


    @Transactional
    public  AddressResponse update(User user, String  contactId, String  addressId, UpdateAddressRequest request){
        // validate
        validationService.validate(request);

        Contact contact = contactRepository.findFirstByUserAndId(user, contactId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "contact not found"));
        Address address = addressRepository.findFirstByContactAndId(contact, addressId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "address not found"));

        // lakukan edit
        address.setCountry(request.getCountry());
        address.setCity(request.getCity());
        address.setStreet(request.getStreet());
        address.setProvince(address.getProvince());
        address.setPostalCode(request.getPostalCode());

        // save to DB
        addressRepository.save(address);
        return  toResponse(address);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAll(User user, String contactId){
        Contact contact = contactRepository.findFirstByUserAndId(user, contactId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "contact not found"));
        return  addressRepository.findAllByContact(contact).stream()
                .map(this::toResponse).toList();
    }


    @Transactional
    public  void delete(User user, String  contactId, String  addressId){
        // cari contact dan ID address
        Contact contact = contactRepository.findFirstByUserAndId(user, contactId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "contact not found"));
        Address address = addressRepository.findFirstByContactAndId(contact, addressId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "address not found"));

        // lakukan penghapusan
        addressRepository.delete(address);
    }


}
