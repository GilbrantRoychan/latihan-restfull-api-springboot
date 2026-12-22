package RoychanGill.belajar_spring_restfull_api.repository;

import RoychanGill.belajar_spring_restfull_api.entity.Contact;
import RoychanGill.belajar_spring_restfull_api.entity.User;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, String > {

    // getContactById
    Optional<Contact> findFirstByUserAndId(User user, String id);


    // by User simulasi DB
    Optional<Contact> findFirstByUser(User user);

     Integer deleteByUserAndId(User user, String  id);

}
