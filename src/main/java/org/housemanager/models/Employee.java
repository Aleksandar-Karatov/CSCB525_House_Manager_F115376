package org.housemanager.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter
@Setter
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "company_id")
    private int companyId;

    public Employee() {}

    public Employee(int id, String name, int companyId) {
        this.id = id;
        this.name = name;
        this.companyId = companyId;
    }
    
    public Employee(String name, int companyId) {
        this.name = name;
        this.companyId = companyId;
    }

    @Override
    public String toString() {
        return "Employee{id=" + id + ", name='" + name + "', companyId=" + companyId + "}";
    }
}
