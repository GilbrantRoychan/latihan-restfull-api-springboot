package RoychanGill.belajar_spring_restfull_api;

import RoychanGill.belajar_spring_restfull_api.entity.Contact;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.ContactResponse;
import RoychanGill.belajar_spring_restfull_api.model.CreateContactRequest;
import RoychanGill.belajar_spring_restfull_api.model.UpdateContactRequest;
import RoychanGill.belajar_spring_restfull_api.model.WebResponse;
import RoychanGill.belajar_spring_restfull_api.repository.ContactRepository;
import RoychanGill.belajar_spring_restfull_api.repository.UserRepository;
import RoychanGill.belajar_spring_restfull_api.security.BCrypt;
import RoychanGill.belajar_spring_restfull_api.service.ContactService;
import jakarta.validation.constraints.AssertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.net.CacheResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import  static  org.springframework.test.web.servlet.MockMvcBuilder.*;
import  static  org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ContactControllerTest {

    @Autowired
    private ContactService service;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        contactRepository.deleteAll();
        userRepository.deleteAll();


        User user = new User();
        user.setUsername("test");
        user.setName("test");
        user.setPassword(BCrypt.hashpw("test", BCrypt.gensalt()));
        user.setToken("test");
        user.setTokenExpiredAt(System.currentTimeMillis() + 1000000);

        userRepository.save(user);
    }

    @Test
    void createContactBadRequest() throws  Exception{
        CreateContactRequest request = new CreateContactRequest();
        request.setFirstName(" ");
        request.setEmail("salah");

        mockMvc.perform(
                post("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("X-API-TOKEN","test")
        ).andExpectAll(
                status().isBadRequest()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });
            Assertions.assertNotNull(response.getErrors());
        });
    }

    @Test
    void createContactSuccess() throws  Exception{
        CreateContactRequest request = new CreateContactRequest();
        request.setFirstName("test Kuy 12323323232");
        request.setEmail("salah@gmail.com");
        request.setLastName("test 123");
        request.setPhone("1234567");

        mockMvc.perform(
                post("/api/contacts")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("X-API-TOKEN","test")
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {
            });
            Assertions.assertNull(response.getErrors());
            Assertions.assertTrue(contactRepository.existsById(response.getData().getId()));
        });
    }


    // getContact Test

    @Test
    void getContactNotFoundTest() throws Exception {

        mockMvc.perform(
                get("/api/contacts/12345689")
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
    void getContactSuccess() throws Exception {
        // cari dulu user nya
        User user = userRepository.findById("test").orElse(null);

        // createContact
        Contact contact = new Contact();
        // id is UUID random
        contact.setUser(user);
        contact.setId(UUID.randomUUID().toString());
        contact.setFirstName("test Gill");
        contact.setLastName("Uji Coba");
        contact.setPhone("123212123");
        contact.setEmail("testGill@gmail.com");

        // save contact dulu
        contactRepository.save(contact);

        mockMvc.perform(
                get("/api/contacts/"+ contact.getId())
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {
            });

            Assertions.assertNull(response.getErrors());
            Assertions.assertEquals(contact.getId(), response.getData().getId());
            Assertions.assertEquals(contact.getFirstName(), response.getData().getFirstName());
            Assertions.assertEquals(contact.getLastName(), response.getData().getLastName());
            Assertions.assertEquals(contact.getPhone(), response.getData().getPhone());
            Assertions.assertEquals(contact.getEmail(), response.getData().getEmail());

        });
    }


    @Test
    void updateContactNotFoundTest() throws Exception {
        mockMvc.perform(
                put("/api/contacts/12345689")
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
    void updateContactSuccess() throws Exception {

        User user = userRepository.findById("test").orElse(null);

        // createContact
        Contact contact = new Contact();
        // id is UUID random
        contact.setUser(user);
        contact.setId(UUID.randomUUID().toString());
        contact.setFirstName("test Gill");
        contact.setLastName("Uji Coba");
        contact.setPhone("123212123");
        contact.setEmail("testGill@gmail.com");

        // save contact dulu
        contactRepository.save(contact);
        UpdateContactRequest newRequest = UpdateContactRequest.builder()
        .firstName("testGIll123")
        .lastName("Update Data")
        .email("updateData@gmail.com")
        .phone("09090987")
        .build();


        // kita create contact lama dulu
        mockMvc.perform(
                put("/api/contacts/"+ contact.getId())
                        .header("X-API-TOKEN", "test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRequest))
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<ContactResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<ContactResponse>>() {
            });

            Assertions.assertNull(response.getErrors());

            // cek berdsarkan contact Baru
            User userDB = userRepository.findById("test").orElse(null);
            Contact contactDB = contactRepository.findFirstByUser(userDB).orElse(null);

            Assertions.assertEquals(contact.getId(), contactDB.getId());
            Assertions.assertEquals(contactDB.getFirstName(), response.getData().getFirstName());
            Assertions.assertEquals(contactDB.getLastName(), response.getData().getLastName());
            Assertions.assertEquals(contactDB.getEmail(), response.getData().getEmail());
            Assertions.assertEquals(contactDB.getPhone(), response.getData().getPhone());

            Assertions.assertEquals(contactDB.getFirstName(), newRequest.getFirstName());
            Assertions.assertEquals(contactDB.getLastName(), newRequest.getLastName());
            Assertions.assertEquals(contactDB.getEmail(), newRequest.getEmail());
            Assertions.assertEquals(contactDB.getPhone(), newRequest.getPhone());
        });
    }


    @Test
    void deleteContactNotFound() throws Exception {
        mockMvc.perform(
                delete("/api/contacts/12345689")
                        .header("X-API-TOKEN", "test")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isNotFound()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });
            Assertions.assertNotNull(response.getErrors());
        });
    }

    @Test
    void deleteContactSuccess() throws Exception {
        User user = userRepository.findById("test").orElseThrow();

        Contact contact = new Contact();
        // id is UUID random
        contact.setUser(user);
        contact.setId(UUID.randomUUID().toString());
        contact.setFirstName("test Gill");
        contact.setLastName("Uji Coba");
        contact.setPhone("123212123");
        contact.setEmail("testGill@gmail.com");

        // save contact dulu
        contactRepository.save(contact);

        mockMvc.perform(
                delete("/api/contacts/"+contact.getId())
                        .header("X-API-TOKEN", "test")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });
            Assertions.assertNull(response.getErrors());
            Assertions.assertEquals("OK", response.getData());
        });
    }

    @Test
    void searchContactSuccess() throws  Exception {
        User user = userRepository.findById("test").orElseThrow();
        List<Contact> contactList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Contact contact = new Contact();
            contact.setUser(user);
            contact.setId(UUID.randomUUID().toString());
            contact.setFirstName("user"+i);
            contact.setLastName("user lastname"+i);
            contact.setEmail("emailTestUser"+i +"@gmail.com");
            contact.setPhone("546441313");
         contactList.add(contact);
        }
        contactRepository.saveAll(contactList);

        mockMvc.perform(
                get("/api/contacts")
                        .param("firstName", "user")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-API-TOKEN", "test")
        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
            WebResponse<Page<ContactResponse>> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<Page<ContactResponse>>>() {
            });
            Assertions.assertEquals(10, response.getData().getTotalPages());
        });
    }
}
