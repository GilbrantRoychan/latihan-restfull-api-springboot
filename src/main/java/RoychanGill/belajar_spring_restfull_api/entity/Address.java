package RoychanGill.belajar_spring_restfull_api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "addresses")
@Entity
public class Address {

    @Id
    private  String  id;

    private  String  street;

    private  String city;

    private  String  province;

    private  String  country;

    @Column(name = "postal_code")
    private  String  postalCode;


    @ManyToOne
    @JoinColumn(name = "contact_id")
    private  Contact contact;



}
