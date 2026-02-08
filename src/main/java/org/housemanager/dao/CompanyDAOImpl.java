package org.housemanager.dao;

import org.housemanager.models.Company;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class CompanyDAOImpl implements CompanyDAO {

    @Override
    public void save(Company company) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(company);
        tx.commit();
        em.close();
    }

    @Override
    public Company findById(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        Company company = em.find(Company.class, id);
        em.close();
        return company;
    }

    @Override
    public List<Company> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        List<Company> companies = em.createQuery("SELECT c FROM Company c", Company.class).getResultList();
        em.close();
        return companies;
    }

    @Override
    public void update(Company company) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.merge(company);
        tx.commit();
        em.close();
    }

    @Override
    public void delete(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        Company company = em.find(Company.class, id);
        if (company != null) {
            em.remove(company);
        }
        tx.commit();
        em.close();
    }
}
