package org.housemanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "buildings")
@Getter
@Setter
public class Building {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(nullable = false)
    private String address;
    
    private int floors;
    
    @Column(name = "total_apartments")
    private int totalApartments;
    
    private double area;
    
    @Column(name = "common_area")
    private double commonArea;
    
    @Column(name = "employee_id")
    private int employeeId;
    
    @Column(name = "fee_per_sqm")
    private double feePerSqm;
    
    @Column(name = "fee_per_elevator_user")
    private double feePerElevatorUser;
    
    @Column(name = "fee_per_pet")
    private double feePerPet;
}
