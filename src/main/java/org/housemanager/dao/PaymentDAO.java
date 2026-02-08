package org.housemanager.dao;

import org.housemanager.models.Payment;
import java.util.List;

public interface PaymentDAO {
    void save(Payment payment);
    Payment findById(int id);
    List<Payment> findAll();
}
