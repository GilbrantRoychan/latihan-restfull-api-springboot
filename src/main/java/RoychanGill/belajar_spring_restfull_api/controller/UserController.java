package RoychanGill.belajar_spring_restfull_api.controller;

import RoychanGill.belajar_spring_restfull_api.annotations.CheckHeader;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.RegisterUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.UpdateUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.UserResponse;
import RoychanGill.belajar_spring_restfull_api.model.WebResponse;
import RoychanGill.belajar_spring_restfull_api.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    @Autowired
    private UserService service;

    @PostMapping(
            path = "/api/users",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<String> register(@RequestBody RegisterUserRequest request){
        service.register(request);

        return  WebResponse.<String>builder()
                .data("OK").build();
    }

    @GetMapping(
            path = "/api/users/current",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader // annotasi khusus untuk mengecek  apakah Header dalam user
    public WebResponse<UserResponse> get(User user){
        UserResponse userResponse = service.get(user);
        return  WebResponse.<UserResponse>builder().data(userResponse).build();

    }

    // lakukan update User
    @PatchMapping(
            path = "/api/users/current",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @CheckHeader
    public  WebResponse<UserResponse> updateUser(User user, @RequestBody UpdateUserRequest userRequest){

        UserResponse update = service.update(user, userRequest);
        return WebResponse.<UserResponse>builder().data(update).build();
    }

}
