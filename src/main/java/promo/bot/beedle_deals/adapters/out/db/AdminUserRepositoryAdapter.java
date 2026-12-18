package promo.bot.beedle_deals.adapters.out.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.ports.AdminUserRepositoryPort;

import java.util.Optional;

@Repository
public class AdminUserRepositoryAdapter implements AdminUserRepositoryPort {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public AdminUser save(AdminUser admin) {
        try {
            entityManager.persist(admin);
            // Flush now so that losing a concurrent setup fails here.
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            throw new AlreadyExistsException("Admin user already configured");
        }
        return admin;
    }

    @Override
    public Optional<AdminUser> find() {
        return entityManager.createQuery("SELECT a FROM AdminUser a", AdminUser.class)
                .getResultStream()
                .findFirst();
    }
}
