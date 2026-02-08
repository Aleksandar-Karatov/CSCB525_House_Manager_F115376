package org.housemanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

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
    
    @Column(name = "area")
    private double builtUpArea;
    
    @Column(name = "common_parts_area")
    private double commonPartsArea;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @OneToMany(mappedBy = "building", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Apartment> apartments = new ArrayList<>();

    @Column(name = "fee_per_sqm")
    private double feePerSqm;
    
    @Column(name = "fee_per_resident_with_elevator")
    private double feePerResidentWithElevator;
    
    @Column(name = "fee_per_pet")
    private double feePerPet;
}
