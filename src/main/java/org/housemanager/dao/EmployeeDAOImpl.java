package org.housemanager.dao;

import org.housemanager.models.Employee;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class EmployeeDAOImpl implements EmployeeDAO {

    @Override
    public void save(Employee employee) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(employee);
        tx.commit();
        em.close();
    }

    @Override
    public Employee findById(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Employee> query = em.createQuery(
                "SELECT e FROM Employee e LEFT JOIN FETCH e.buildings WHERE e.id = :id", 
                Employee.class);
            query.setParameter("id", id);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Employee> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        List<Employee> employees = em.createQuery("SELECT e FROM Employee e JOIN FETCH e.company", Employee.class).getResultList();
        em.close();
        return employees;
    }

    @Override
    public List<Employee> findByCompanyId(int companyId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Employee> query = em.createQuery(
            "SELECT e FROM Employee e JOIN FETCH e.company WHERE e.company.id = :companyId", 
            Employee.class
        );
        query.setParameter("companyId", companyId);
        List<Employee> employees = query.getResultList();
        em.close();
        return employees;
    }

    @Override
    public void update(Employee employee) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.merge(employee);
        tx.commit();
        em.close();
    }

    @Override
    public void delete(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        Employee employee = em.find(Employee.class, id);
        if (employee != null) {
            em.remove(employee);
        }
        tx.commit();
        em.close();
    }
}
