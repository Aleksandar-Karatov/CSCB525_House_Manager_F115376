package org.housemanager.dao;

import org.housemanager.models.Payment;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class PaymentDAOImpl implements PaymentDAO {

    @Override
    public void save(Payment payment) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(payment);
        tx.commit();
        em.close();
    }

    @Override
    public Payment findById(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        Payment payment = em.find(Payment.class, id);
        em.close();
        return payment;
    }

    @Override
    public List<Payment> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        List<Payment> payments = em.createQuery("SELECT p FROM Payment p", Payment.class).getResultList();
        em.close();
        return payments;
    }
}
