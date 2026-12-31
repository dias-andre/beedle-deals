package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.model.AdminUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AdminUserRepository {

    @PersistenceContext
    private EntityManager entityManager;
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
    public Optional<AdminUser> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(AdminUser.class, id));
    }
    public Optional<AdminUser> findByUsername(String username) {
        AdminUser user = entityManager
                .createQuery("SELECT a FROM AdminUser a WHERE a.username = :username", AdminUser.class)
                .setParameter("username", username)
                .getSingleResultOrNull();
        return Optional.ofNullable(user);
    }
    public List<AdminUser> findAll() {
        return selectAll().getResultList();
    }
    /** Same as {@link #findAll()}, but keeps the users locked until the transaction ends. */
    public List<AdminUser> findAllForUpdate() {
        return selectAll().setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
    }
    public void delete(AdminUser admin) {
        entityManager.remove(admin);
    }

    private TypedQuery<AdminUser> selectAll() {
        return entityManager.createQuery("SELECT a FROM AdminUser a ORDER BY a.username", AdminUser.class);
    }
}
