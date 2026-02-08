package org.housemanager.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentDTO {
    private int id;
    private int companyId;
    private int employeeId;
    private int buildingId;
    private int apartmentId;
    private double amount;
    private LocalDate date;
}
