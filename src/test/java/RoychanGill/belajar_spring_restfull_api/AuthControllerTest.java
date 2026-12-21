package RoychanGill.belajar_spring_restfull_api;

import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.LoginUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.TokenResponse;
import RoychanGill.belajar_spring_restfull_api.model.WebResponse;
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

import java.net.UnknownServiceException;

import  static  org.springframework.test.web.servlet.MockMvcBuilder.*;
import  static  org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import  static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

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
    void loginFailedTest() throws Exception {

        LoginUserRequest request = new LoginUserRequest();
        request.setUsername("test");
        request.setPassword("test");

        mockMvc.perform(
                post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request))

        ).andExpectAll(
                status().isUnauthorized()
        ).andDo( result -> {
            WebResponse<String> response  = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {
            });

            Assertions.assertNotNull(response.getErrors());
        });
    }

    @Test
    void loginFailedWrongPassword() throws Exception {

        User user = new User();
        user.setName("test");
        user.setUsername("test");
        user.setPassword(BCrypt.hashpw("test", BCrypt.gensalt()));
        repository.save(user);

        LoginUserRequest request = new LoginUserRequest();
        request.setUsername("test");
        request.setPassword("Salah"); // simulasi password salah

        mockMvc.perform(
                post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request))

        ).andExpectAll(
                status().isUnauthorized()
        ).andDo( result -> {
            WebResponse<String> response  = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {
            });

            Assertions.assertNotNull(response.getErrors());
        });
    }

    @Test
    void loginSuccess() throws Exception {

        User user = new User();
        user.setName("test");
        user.setUsername("test");
        user.setPassword(BCrypt.hashpw("test", BCrypt.gensalt()));
        repository.save(user);

        LoginUserRequest request = new LoginUserRequest();
        request.setUsername("test");
        request.setPassword("test"); // simulasi password salah

        mockMvc.perform(
                post("/api/auth/login")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request))

        ).andExpectAll(
                status().isOk()
        ).andDo( result -> {
            WebResponse<TokenResponse> response  = mapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {
            });

            Assertions.assertNull(response.getErrors());
            Assertions.assertNotNull(response.getData().getToken());
            Assertions.assertNotNull(response.getData().getExpiredAt());

            User user1 = repository.findById("test").orElse(null);
            Assertions.assertNotNull(user1);
            Assertions.assertEquals(user1.getToken(), response.getData().getToken());
            Assertions.assertEquals(user1.getTokenExpiredAt(), response.getData().getExpiredAt());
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
