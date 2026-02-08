package org.housemanager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResidentDTO {
    private int id;
    private int apartmentId;
    private String name;
    private int age;
    private boolean usesElevator;
}
