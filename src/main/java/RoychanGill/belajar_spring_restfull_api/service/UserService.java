package RoychanGill.belajar_spring_restfull_api.service;

import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.RegisterUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.UpdateUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.UserResponse;
import RoychanGill.belajar_spring_restfull_api.repository.UserRepository;
import RoychanGill.belajar_spring_restfull_api.security.BCrypt;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.Set;


@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private ValidationService validationService;



    @Transactional
    public  void register(RegisterUserRequest request){

        validationService.validate(request);
        if (repository.existsById(request.getUsername())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"username already registered");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()))
                .name(request.getName())
                .build();

        repository.save(user);
    }

    public  UserResponse get(User user){
        return  UserResponse.builder()
                .username(user.getName())
                .name(user.getName())
                .build();
    }

    @Transactional
    public UserResponse update(User user, UpdateUserRequest request){
        validationService.validate(request);
        if (Objects.nonNull(request.getName())){
            user.setName(request.getName());
        }

        if (Objects.nonNull(request.getPassword())){
            user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
        }

        // lakukan save / update data baru
        repository.save(user);

        return  UserResponse.builder()
                .name(user.getName())
                .username(user.getUsername())
                .build();
    }






}
