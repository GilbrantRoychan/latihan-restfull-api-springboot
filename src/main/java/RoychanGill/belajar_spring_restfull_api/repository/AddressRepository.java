package RoychanGill.belajar_spring_restfull_api.repository;

import RoychanGill.belajar_spring_restfull_api.entity.Address;
import RoychanGill.belajar_spring_restfull_api.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, String > {

    Optional<Address> findFirstByContactAndId(Contact contact, String  id);

    // getAllByContact and ID
    List<Address> findAllByContact(Contact contact);
}
