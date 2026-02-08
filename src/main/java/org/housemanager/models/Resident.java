package org.housemanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "residents")
@Getter
@Setter
public class Resident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "apartment_id")
    private int apartmentId;
    
    private String name;
    private int age;
    
    @Column(name = "uses_elevator")
    private boolean usesElevator;
}
