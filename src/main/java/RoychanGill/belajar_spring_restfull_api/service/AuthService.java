package RoychanGill.belajar_spring_restfull_api.service;

import RoychanGill.belajar_spring_restfull_api.entity.User;
import RoychanGill.belajar_spring_restfull_api.model.LoginUserRequest;
import RoychanGill.belajar_spring_restfull_api.model.TokenResponse;
import RoychanGill.belajar_spring_restfull_api.repository.UserRepository;
import RoychanGill.belajar_spring_restfull_api.security.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private  ValidationService validationService;


    @Transactional
    public TokenResponse login(LoginUserRequest  request){
        validationService.validate(request);

        User user = repository.findById(request.getUsername()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password wrong"));

        if (BCrypt.checkpw(request.getPassword(), user.getPassword())){

            user.setToken(UUID.randomUUID().toString());
            user.setTokenExpiredAt(next30Days());

            repository.save(user);

            return  TokenResponse.builder()
                    .token(user.getToken())
                    .expiredAt(user.getTokenExpiredAt())
                    .build();

        }else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password wrong");
        }
    }

    public  Long next30Days(){
        return  System.currentTimeMillis() + (1000 * 16 * 24 * 30);
    }


    @Transactional
    public void userLogout(User user) {
        // cek di controller
        user.setToken(null);
        user.setTokenExpiredAt(null);

        repository.save(user);
    }
}
