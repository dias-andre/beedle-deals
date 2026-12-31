package promo.bot.beedle_deals.adapters.out.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.ports.AdminUserRepositoryPort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AdminUserRepositoryAdapter implements AdminUserRepositoryPort {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public AdminUser save(AdminUser admin) {
        try {
            entityManager.persist(admin);
            // Flush now so that a taken username fails here.
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new AlreadyExistsException("Username already in use");
        }
        return admin;
    }

    @Override
    public Optional<AdminUser> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(AdminUser.class, id));
    }

    @Override
    public Optional<AdminUser> findByUsername(String username) {
        AdminUser user = entityManager
                .createQuery("SELECT a FROM AdminUser a WHERE a.username = :username", AdminUser.class)
                .setParameter("username", username)
                .getSingleResultOrNull();
        return Optional.ofNullable(user);
    }

    @Override
    public List<AdminUser> findAll() {
        return selectAll().getResultList();
    }

    @Override
    public List<AdminUser> findAllForUpdate() {
        return selectAll().setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
    }

    @Override
    public void delete(AdminUser admin) {
        entityManager.remove(admin);
    }

    private TypedQuery<AdminUser> selectAll() {
        return entityManager.createQuery("SELECT a FROM AdminUser a ORDER BY a.username", AdminUser.class);
    }
}
