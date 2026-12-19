package RoychanGill.belajar_spring_restfull_api.repository;

import RoychanGill.belajar_spring_restfull_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String > {


    Optional<User> findFirstByToken(String  token);


}
