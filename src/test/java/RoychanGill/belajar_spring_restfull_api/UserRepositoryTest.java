package RoychanGill.belajar_spring_restfull_api;

import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.RegisterUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.UpdateUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.UserResponse;
import RoychanGill.belajar_spring_restfull_api.model.WebResponse;
import RoychanGill.belajar_spring_restfull_api.repository.UserRepository;
import RoychanGill.belajar_spring_restfull_api.security.BCrypt;
import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import  static org.springframework.test.web.servlet.MockMvcBuilder.*;
import  static  org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;


@SpringBootTest
@AutoConfigureMockMvc
@Slf4j
public class UserRepositoryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository repository;

    @Autowired
    private ObjectMapper mapper;


    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void testRegisterSuccess() throws  Exception{

        RegisterUserRequest registerUserRequest= new RegisterUserRequest();
        registerUserRequest.setUsername("test");
        registerUserRequest.setPassword("test");
        registerUserRequest.setName("test");


        mockMvc.perform(
                post("/api/users")
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(mapper.writeValueAsString(registerUserRequest))
        ).andExpectAll(
                status().isOk()
        ).andDo( result -> {
            WebResponse<String> response = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
                    });

            Assertions.assertEquals("OK", response.getData());
            Assertions.assertTrue(BCrypt.checkpw(registerUserRequest.getPassword(),"$2a$10$dp4BO5WaKQtm6Xj.oD9mzOTJEQgfj4rJ/y6mjm0UzkJeZ/s7pn2Qq" ));

                }
        );
    }

    @Test
    void getUserUnauthorizedTest() throws  Exception {
        mockMvc.perform(
                get("/api/users/current")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("X-API-TOKEN", "notfound")
        ).andExpectAll(
                status().isUnauthorized()
        ).andDo( result -> {
            WebResponse<String> response = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());

        });
    }

    @Test
    void getUserTokenNotSend() throws  Exception {
        mockMvc.perform(
                get("/api/users/current")
                        .accept(MediaType.APPLICATION_JSON)
        ).andExpectAll(
                status().isUnauthorized()
        ).andDo( result -> {
            WebResponse<String> response = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());

        });
    }

    @Test
    void getUserSuccessTest() throws  Exception {
        User user = new User().builder()
                .name("test")
                .username("test")
                .password("test")
                .token("test")
                .tokenExpiredAt(System.currentTimeMillis() + 100000L)
                .build();

        repository.save(user);
        mockMvc.perform(
                get("/api/users/current")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("X-API-TOKEN", "test")
        ).andExpectAll(
                status().isOk()
        ).andDo( result -> {
            WebResponse<UserResponse> response = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<UserResponse>>() {
            });

            Assertions.assertNull(response.getErrors());
            Assertions.assertEquals("test", response.getData().getUsername());
            Assertions.assertEquals("test", response.getData().getName());

        });
    }


    @Test
    void getUserTokenExpired() throws  Exception {
        User user = new User().builder()
                .name("test")
                .username("test")
                .password("test")
                .token("test")
                .tokenExpiredAt(System.currentTimeMillis() - 100000L)
                .build();

        repository.save(user);
        mockMvc.perform(
                get("/api/users/current")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("X-API-TOKEN", "test")
        ).andExpectAll(
                status().isUnauthorized()
        ).andDo( result -> {
            WebResponse<UserResponse> response = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<UserResponse>>() {
            });

            Assertions.assertNotNull(response.getErrors());

        });
    }

    @Test
    void updateUserUnauthorized() throws  Exception {
        UpdateUserRequest request = new UpdateUserRequest();



        mockMvc.perform(
                patch("/api/users/current")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request))
        ).andExpectAll(
                status().isUnauthorized()
        ).andDo( result -> {
            WebResponse<String> response = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<String>>() {
            });

            Assertions.assertNotNull(response.getErrors());

        });
    }

    @Test
    void updateUserSuccessTest() throws  Exception {

        User user = new User().builder()
                .name("test")
                .username("test")
                .password("test")
                .token("test")
                .tokenExpiredAt(System.currentTimeMillis() + 100000L)
                .build();

        repository.save(user);
        log.info("USER:  {}" , user.getName());

        // misal simulasi update
        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Update Test");
        request.setPassword("Update Test");
        log.info("REQ:  {}" , request.getName());





        mockMvc.perform(
                patch("/api/users/current")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-API-TOKEN", "test")
                        .content(mapper.writeValueAsString(request))
        ).andExpectAll(
                status().isOk()
        ).andDo( result -> {
            WebResponse<UserResponse> response = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<WebResponse<UserResponse>>() {
            });

            Assertions.assertNull(response.getErrors());
            Assertions.assertEquals("Update Test", response.getData().getName());
            Assertions.assertEquals("test", response.getData().getUsername());

             // lakukan perbadinaghn lansgung dengan di DB
            User userDB = repository.findById("test").orElse(null);
            Assertions.assertNotNull(userDB);
            Assertions.assertTrue(BCrypt.checkpw("Update Test", userDB.getPassword()));
        });
    }

    @Test
    void userDeleteTest()throws  Exception{

        User user = new User().builder()
                .name("test")
                .username("test")
                .password("test")
                .token("test")
                .tokenExpiredAt(System.currentTimeMillis() + 100000L)
                .build();

        repository.save(user);


        mockMvc.perform(
                delete("/api/auth/logout")
                        .header("X-API-TOKEN","test")
                        .accept(MediaType.APPLICATION_JSON)

        ).andExpectAll(
                status().isOk()
        ).andDo(result -> {
             WebResponse<String > response = mapper.readValue (result.getResponse().getContentAsString(), new TypeReference<WebResponse<String > >() {
            });

             Assertions.assertNull(response.getErrors());
        });
    }

    @Test
    void userDeleteUnauthorized()throws  Exception{

        mockMvc.perform(
                delete("/api/auth/logout")
                        .accept(MediaType.APPLICATION_JSON)

        ).andExpectAll(
                status().isUnauthorized()
        ).andDo(result -> {
            WebResponse<String > response = mapper.readValue (result.getResponse().getContentAsString(), new TypeReference<WebResponse<String > >() {
            });

            Assertions.assertNotNull(response.getErrors());
        });
    }
}
