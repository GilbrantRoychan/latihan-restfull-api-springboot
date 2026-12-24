package RoychanGill.belajar_spring_restfull_api.controller;

import RoychanGill.belajar_spring_restfull_api.entity.Address;
import RoychanGill.belajar_spring_restfull_api.entity.Contact;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.*;
import RoychanGill.belajar_spring_restfull_api.repository.AddressRepository;
import RoychanGill.belajar_spring_restfull_api.repository.ContactRepository;
import RoychanGill.belajar_spring_restfull_api.repository.UserRepository;
import RoychanGill.belajar_spring_restfull_api.security.BCrypt;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import  static  org.springframework.test.web.servlet.MockMvcBuilder.*;
import  static  org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;

@AutoConfigureMockMvc
@SpringBootTest
class AddressControllerTest {

    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private ContactRepository contactRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        addressRepository.deleteAll();
        contactRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setUsername("test");
        user.setName("test");
        user.setPassword(BCrypt.hashpw("test", BCrypt.gensalt()));
        user.setToken("test");
        user.setTokenExpiredAt(System.currentTimeMillis() + 1000000);

        userRepository.save(user);

        Contact contact = new Contact();
        // id is UUID random
        contact.setUser(user);
        contact.setId("test");
        contact.setFirstName("test Gill");
        contact.setLastName("Uji Coba");
        contact.setPhone("123212123");
        contact.setEmail("testGill@gmail.com");

        // save contact dulu
        contactRepository.save(contact);
    }

    @Test
    void addAddressBadRequest() throws  Exception{
        CreateAddressRequest request = new CreateAddressRequest();
        request.setCountry(" ");

        mockMvc.perform(
                post("/api/contacts/test/addresses")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpectAll(
                status().isBadRequest()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());


        });
    }

    @Test
    void addAddressSuccess() throws  Exception{
        CreateAddressRequest request = new CreateAddressRequest();
        request.setStreet("Gonjen Punya");
        request.setPostalCode("1234");
        request.setProvince("YGC City");
        request.setCountry("Konoha");
        request.setCity("Bantuel");

        mockMvc.perform(
                post("/api/contacts/test/addresses")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<AddressResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<AddressResponse>>() {
            });

            Assertions.assertNotNull(response.getErrors());
            Assertions.assertEquals(request.getStreet(), response.getData().getStreet());
            Assertions.assertEquals(request.getPostalCode(), response.getData().getPostalCode());
            Assertions.assertEquals(request.getCity(), response.getData().getCity());
            Assertions.assertEquals(request.getCountry(), response.getData().getCountry());
            Assertions.assertEquals(request.getProvince(), response.getData().getProvince());


        });
    }


    @Test
    void getAddressNotFound() throws  Exception{

        mockMvc.perform(
                get("/api/contacts/test/addresses/test")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isNotFound()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());
        });
    }


    @Test
    void getAddressSuccess() throws  Exception{

        Contact contact = contactRepository.findById("test").orElseThrow();
        Address address =  new Address();
        address.setPostalCode("121212");
        address.setProvince("YKC");
        address.setStreet("JGJ");
        address.setCity("Buantul");
        address.setCountry("Kohoha");
        address.setContact(contact);
        address.setId("test");

        addressRepository.save(address);

        mockMvc.perform(
                get("/api/contacts/test/addresses/test")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<AddressResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<AddressResponse>>() {
            });

            Assertions.assertNull(response.getErrors());
            Assertions.assertEquals(address.getId(), response.getData().getId());
            Assertions.assertEquals(address.getStreet(), response.getData().getStreet());
            Assertions.assertEquals(address.getCity(), response.getData().getCity());
            Assertions.assertEquals(address.getProvince(), response.getData().getProvince());
            Assertions.assertEquals(address.getCountry(), response.getData().getCountry());
            Assertions.assertEquals(address.getPostalCode(), response.getData().getPostalCode());
        });
    }


    @Test
    void updateAddressNotFoundTest() throws Exception {
        UpdateAddressRequest request = new UpdateAddressRequest();
        request.setCountry("");
        mockMvc.perform(
                put("/api/contacts/test/addresses/test")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        ).andExpectAll(
                status().isBadRequest()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());

        });
    }



    @Test
    void updateaddressSuccess() throws Exception {

        Contact contact = contactRepository.findById("test").orElse(null);

        // address
       Address address = new Address();
        // id is UUID random
        address.setId("test");
        address.setStreet("jalan test");
        address.setCity("kota test");
        address.setCountry("negara test");
        address.setContact(contact);
        address.setProvince("profinsi Test");
        address.setPostalCode("121212");


        // save contact dulu
        addressRepository.save(address);

        // lakukan Request
        UpdateAddressRequest newRequest = UpdateAddressRequest.builder()
                .city("City yang dirubah")
                .postalCode("121222")
                .street("Jalan berubah")
                .province("PropinsiBerubah")
                .country("negera Angin")
                .build();
        // kita create contact lama dulu
        mockMvc.perform(
                put("/api/contacts/test/addresses/test")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRequest))
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<AddressResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<AddressResponse>>() {
            });

            Assertions.assertNull(response.getErrors());

            // cek berdsarkan contact Baru
            User userDB = userRepository.findById("test").orElse(null);
            Contact contactDB = contactRepository.findFirstByUser(userDB).orElse(null);
            Address addressDB = addressRepository.findFirstByContactAndId(contactDB, "test").orElse(null);

            // cek DB dengan cek response
            Assertions.assertEquals(addressDB.getId(), response.getData().getId());
            Assertions.assertEquals(addressDB.getPostalCode(), response.getData().getPostalCode());
            Assertions.assertEquals(addressDB.getCountry(), response.getData().getCountry());
            Assertions.assertEquals(addressDB.getStreet(), response.getData().getStreet());
            Assertions.assertEquals(addressDB.getCity(), response.getData().getCity());


            // cek DB dengan cek request
            Assertions.assertEquals(addressDB.getPostalCode(), newRequest.getPostalCode());
            Assertions.assertEquals(addressDB.getCountry(), newRequest.getCountry());
            Assertions.assertEquals(addressDB.getStreet(), newRequest.getStreet());
            Assertions.assertEquals(addressDB.getCity(), newRequest.getCity());
        });
    }

    @Test
    void getAllAddrressNotFound() throws Exception {

        mockMvc.perform(
                get("/api/contacts/test/addresses")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isNotFound()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());

        });
    }

@Test
    void getAllAddrressSuccess() throws Exception {
        User user = userRepository.findById("test").orElseThrow();
        Contact contact = contactRepository.findFirstByUserAndId(user, "test").orElseThrow();

        // membuat 2 Addresss
    Address address = new Address();
    // id is UUID random
    address.setId("test");
    address.setStreet("jalan test");
    address.setCity("kota test");
    address.setCountry("negara test");
    address.setContact(contact);
    address.setProvince("profinsi Test");
    address.setPostalCode("121212");


    // save contact dulu
    addressRepository.save(address);

    Address address1 = new Address();
    // id is UUID random
    address1.setId("test1");
    address1.setStreet("jalan test1");
    address1.setCity("kota test1");
    address1.setCountry("negara test1");
    address1.setContact(contact);
    address1.setProvince("profinsi Test1");
    address1.setPostalCode("121212111");

    addressRepository.save(address1);

        mockMvc.perform(
                get("/api/contacts/test/addresses")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<List<AddressResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<List<AddressResponse>>>() {
            });

            Assertions.assertNull(response.getErrors());

            Assertions.assertEquals(2, response.getData().size());

        });
    }


    @Test
    void deleteAddressNotFound() throws Exception {

        mockMvc.perform(
                delete("/api/contacts/test/addresses/test")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isNotFound()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());

        });
    }

    @Test
    void deleteAddressSuccess() throws Exception {
        User user = userRepository.findById("test").orElseThrow();
        Contact contact = contactRepository.findFirstByUserAndId(user, "test").orElseThrow();

        // membuat 2 Addresss
        Address address = new Address();
        // id is UUID random
        address.setId("testDelete");
        address.setStreet("jalan test");
        address.setCity("kota test");
        address.setCountry("negara test");
        address.setContact(contact);
        address.setProvince("profinsi Test");
        address.setPostalCode("121212");


        // save contact dulu
        addressRepository.save(address);


        mockMvc.perform(
                delete("/api/contacts/test/addresses/testDelete")
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNull(response.getErrors());
            Assertions.assertEquals("OK", response.getData());

        });
    }


}