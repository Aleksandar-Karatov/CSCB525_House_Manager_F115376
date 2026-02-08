package org.housemanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "apartments")
@Getter
@Setter
public class Apartment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "number", nullable = false)
    private String number;
    
    private double area;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "number_of_residents")
    private int numberOfResidents;

    @Column(name = "elevator_users_count")
    private int elevatorUsersCount;
    
    private boolean hasPet;

    @Column(name = "last_payment_date")
    private LocalDate lastPaymentDate;
}
