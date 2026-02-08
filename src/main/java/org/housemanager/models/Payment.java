package org.housemanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
@Getter
@Setter
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "company_id")
    private int companyId;
    
    @Column(name = "employee_id")
    private int employeeId;
    
    @Column(name = "building_id")
    private int buildingId;
    
    @Column(name = "apartment_id")
    private int apartmentId;
    
    private double amount;
    private LocalDate date;
}
