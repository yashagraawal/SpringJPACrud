package org.springjpacrud;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private static final EntityManagerFactory ENTITY_MANAGER_FACTORY =
            Persistence.createEntityManagerFactory("springJpaCrudPU");

    public Users create(Users user) {
        EntityManager entityManager = ENTITY_MANAGER_FACTORY.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(user);
            transaction.commit();
            return user;
        } catch (RuntimeException ex) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw ex;
        } finally {
            entityManager.close();
        }
    }

    public Optional<Users> getById(Integer id) {
        EntityManager entityManager = ENTITY_MANAGER_FACTORY.createEntityManager();
        try {
            return Optional.ofNullable(entityManager.find(Users.class, id));
        } finally {
            entityManager.close();
        }
    }

    public List<Users> getAll() {
        EntityManager entityManager = ENTITY_MANAGER_FACTORY.createEntityManager();
        try {
            return entityManager.createQuery("select u from Users u order by u.id", Users.class)
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }

    public Optional<Users> update(Integer id, Users updatedUser) {
        EntityManager entityManager = ENTITY_MANAGER_FACTORY.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            Users existing = entityManager.find(Users.class, id);
            if (existing == null) {
                transaction.commit();
                return Optional.empty();
            }

            existing.setName(updatedUser.getName());
            existing.setAge(updatedUser.getAge());
            existing.setEmail(updatedUser.getEmail());
            existing.setLocation(updatedUser.getLocation());
            transaction.commit();
            return Optional.of(existing);
        } catch (RuntimeException ex) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw ex;
        } finally {
            entityManager.close();
        }
    }

    public boolean delete(Integer id) {
        EntityManager entityManager = ENTITY_MANAGER_FACTORY.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            Users existing = entityManager.find(Users.class, id);
            if (existing == null) {
                transaction.commit();
                return false;
            }

            entityManager.remove(existing);
            transaction.commit();
            return true;
        } catch (RuntimeException ex) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw ex;
        } finally {
            entityManager.close();
        }
    }
}
