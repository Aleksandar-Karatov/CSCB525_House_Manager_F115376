package org.housemanager.service;

import org.housemanager.dao.*;
import org.housemanager.dto.PaymentDTO;
import org.housemanager.models.*;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PaymentService {
    private final PaymentDAO paymentDAO = new PaymentDAOImpl();
    private final ApartmentDAO apartmentDAO = new ApartmentDAOImpl();

    public List<PaymentDTO> findAll() {
        return paymentDAO.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public double calculateFee(Apartment apartment) {
        if (apartment == null) {
            return 0.0;
        }
        Building building = apartment.getBuilding();
        if (building == null) {
            return 0.0;
        }

        double amount = apartment.getArea() * building.getFeePerSqm();
        amount += apartment.getElevatorUsersCount() * building.getFeePerResidentWithElevator();
        if (apartment.isHasPet()) {
            amount += building.getFeePerPet();
        }
        return amount;
    }

    public PaymentDTO makePaymentForApartment(int apartmentId) {
        Apartment apartment = apartmentDAO.findById(apartmentId);
        if (apartment == null) {
            throw new IllegalArgumentException("Apartment not found");
        }

        if (apartment.getLastPaymentDate() != null && apartment.getLastPaymentDate().isAfter(LocalDate.now().minusDays(30))) {
            throw new IllegalStateException("A payment has already been made for this apartment in the last 30 days.");
        }

        double amount = calculateFee(apartment);

        Payment payment = new Payment();
        payment.setApartment(apartment);
        payment.setBuilding(apartment.getBuilding());
        payment.setEmployee(apartment.getBuilding().getEmployee());
        payment.setCompany(apartment.getBuilding().getEmployee().getCompany());
        payment.setAmount(amount);
        payment.setDate(LocalDate.now());

        paymentDAO.save(payment);

        apartment.setLastPaymentDate(LocalDate.now());
        apartmentDAO.update(apartment);

        savePaymentToFile(payment);
        
        return toDTO(payment);
    }

    private void savePaymentToFile(Payment payment) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("payments.txt", true))) {
            String paymentInfo = String.format(
                "Company: %s, Employee: %s, Building: %s, Apartment: %s, Amount: %.2f, Date: %s",
                payment.getCompany().getName(),
                payment.getEmployee().getName(),
                payment.getBuilding().getAddress(),
                payment.getApartment().getNumber(),
                payment.getAmount(),
                payment.getDate().toString()
            );
            writer.println(paymentInfo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private PaymentDTO toDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        if (payment.getCompany() != null) dto.setCompanyId(payment.getCompany().getId());
        if (payment.getEmployee() != null) dto.setEmployeeId(payment.getEmployee().getId());
        if (payment.getBuilding() != null) dto.setBuildingId(payment.getBuilding().getId());
        if (payment.getApartment() != null) dto.setApartmentId(payment.getApartment().getId());
        dto.setAmount(payment.getAmount());
        dto.setDate(payment.getDate());
        return dto;
    }
}
