package org.housemanager.dao;

import org.housemanager.models.Payment;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
    public List<Payment> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        return em.createQuery("SELECT p FROM Payment p", Payment.class).getResultList();
    }

    @Override
    public double sumByEmployeeForPeriod(int employeeId, LocalDate startDate, LocalDate endDate) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Double> query = em.createQuery(
            "SELECT COALESCE(SUM(p.amount), 0.0) FROM Payment p WHERE p.employee.id = :employeeId AND p.date BETWEEN :startDate AND :endDate", 
            Double.class);
        query.setParameter("employeeId", employeeId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        Double result = query.getSingleResult();
        em.close();
        return result;
    }

    @Override
    public double sumByCompanyForPeriod(int companyId, LocalDate startDate, LocalDate endDate) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Double> query = em.createQuery(
            "SELECT COALESCE(SUM(p.amount), 0.0) FROM Payment p WHERE p.company.id = :companyId AND p.date BETWEEN :startDate AND :endDate", 
            Double.class);
        query.setParameter("companyId", companyId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        Double result = query.getSingleResult();
        em.close();
        return result;
    }

    @Override
    public List<Map<String, Object>> getMonthlyRevenueForCompany(int companyId, int months) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(months - 1).withDayOfMonth(1);

        TypedQuery<Map<String, Object>> query = em.createQuery(
            "SELECT NEW map(FUNCTION('FORMATDATETIME', p.date, 'yyyy-MM') as month, SUM(p.amount) as total) " +
            "FROM Payment p " +
            "WHERE p.company.id = :companyId AND p.date BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('FORMATDATETIME', p.date, 'yyyy-MM') " +
            "ORDER BY month ASC", 
            (Class<Map<String, Object>>)(Class)Map.class
        );
        query.setParameter("companyId", companyId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        
        List<Map<String, Object>> results = query.getResultList();
        em.close();
        return results;
    }

    @Override
    public List<Map<String, Object>> getMonthlyRevenueForAllCompanies(int months) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(months - 1).withDayOfMonth(1);

        TypedQuery<Map<String, Object>> query = em.createQuery(
            "SELECT NEW map(FUNCTION('FORMATDATETIME', p.date, 'yyyy-MM') as month, SUM(p.amount) as total) " +
            "FROM Payment p " +
            "WHERE p.date BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('FORMATDATETIME', p.date, 'yyyy-MM') " +
            "ORDER BY month ASC",
            (Class<Map<String, Object>>)(Class)Map.class
        );
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);

        List<Map<String, Object>> results = query.getResultList();
        em.close();
        return results;
    }
}
