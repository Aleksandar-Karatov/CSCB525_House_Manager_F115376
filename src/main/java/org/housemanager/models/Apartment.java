package org.housemanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "apartments")
@Getter
@Setter
public class Apartment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "building_id")
    private int buildingId;
    
    private int number;
    private double area;
    private int floor;
    
    @Column(name = "owner_name")
    private String ownerName;
    
    @Column(name = "has_pet")
    private boolean hasPet;
}
