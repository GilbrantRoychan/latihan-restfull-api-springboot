package RoychanGill.belajar_spring_restfull_api.controller;

import RoychanGill.belajar_spring_restfull_api.annotations.CheckHeader;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.LoginUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.TokenResponse;
import RoychanGill.belajar_spring_restfull_api.model.WebResponse;
import RoychanGill.belajar_spring_restfull_api.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.awt.*;

@RestController
public class AuthController {

    @Autowired
    private AuthService authService;


    @PostMapping(
            path = "/api/auth/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces =  MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<TokenResponse> login(@RequestBody LoginUserRequest request){

        TokenResponse tokenResponse = authService.login(request);
        return WebResponse.<TokenResponse>builder().data(tokenResponse).build();
    }

    @DeleteMapping(
            path = "/api/auth/logout",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public  WebResponse<String> logout(User user){
        authService.userLogout(user);
        return  WebResponse.<String >builder().data("Ok").build();
    }
}
