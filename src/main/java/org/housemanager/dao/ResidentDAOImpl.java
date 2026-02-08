package org.housemanager.dao;

import org.housemanager.models.Resident;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class ResidentDAOImpl implements ResidentDAO {

    @Override
    public void save(Resident resident) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(resident);
        tx.commit();
        em.close();
    }

    @Override
    public Resident findById(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        Resident resident = em.find(Resident.class, id);
        em.close();
        return resident;
    }

    @Override
    public List<Resident> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        List<Resident> residents = em.createQuery("SELECT r FROM Resident r", Resident.class).getResultList();
        em.close();
        return residents;
    }

    @Override
    public List<Resident> findByApartmentId(int apartmentId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Resident> query = em.createQuery("SELECT r FROM Resident r WHERE r.apartmentId = :apartmentId", Resident.class);
        query.setParameter("apartmentId", apartmentId);
        List<Resident> residents = query.getResultList();
        em.close();
        return residents;
    }

    @Override
    public void update(Resident resident) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.merge(resident);
        tx.commit();
        em.close();
    }

    @Override
    public void delete(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        Resident resident = em.find(Resident.class, id);
        if (resident != null) {
            em.remove(resident);
        }
        tx.commit();
        em.close();
    }
}
