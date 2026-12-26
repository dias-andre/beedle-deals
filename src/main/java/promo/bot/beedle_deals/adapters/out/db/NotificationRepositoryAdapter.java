package promo.bot.beedle_deals.adapters.out.db;

import java.util.List;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.ports.NotificationRepositoryPort;

@Repository
public class NotificationRepositoryAdapter implements NotificationRepositoryPort {
  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public NotificationModel save(NotificationModel notification) {
    try {
      entityManager.persist(notification);
      // Flush now so that a concurrent duplicate fails here, before anything is posted.
      entityManager.flush();
    } catch (ConstraintViolationException e) {
      throw new AlreadyExistsException("This deal conflicts with one that was just sent");
    }
    return notification;
  }

  @Override
  public NotificationModel update(NotificationModel notification) {
    entityManager.merge(notification);
    return notification;
  }

  @Override
  public boolean delete(NotificationModel notification) {
    int affectedLines = entityManager
        .createQuery("DELETE FROM NotificationModel n WHERE n.id = :notificationId")
        .setParameter("notificationId", notification.getId())
        .executeUpdate();

    return affectedLines > 0;
  }

  @Override
  public Optional<NotificationModel> find(NotificationModel notification) {
    NotificationModel notificationFound = entityManager
        .createQuery("SELECT n FROM NotificationModel n WHERE n.id = :notificationId", NotificationModel.class)
        .setParameter("notificationId", notification.getId())
        .getSingleResultOrNull();

    return Optional.ofNullable(notificationFound);
  }

  @Override
  public boolean existsByDeal(String platform, String externalId, Integer priceInCents) {
    Long total = entityManager
        .createQuery("SELECT COUNT(n) FROM NotificationModel n WHERE n.platform = :platform "
            + "AND n.externalId = :externalId AND n.priceInCents = :price", Long.class)
        .setParameter("platform", platform)
        .setParameter("externalId", externalId)
        .setParameter("price", priceInCents)
        .getSingleResult();
    return total > 0;
  }

  @Override
  public List<NotificationModel> findLatest(int offset, int limit) {
    return entityManager
        .createQuery("SELECT n FROM NotificationModel n JOIN FETCH n.product ORDER BY n.notifiedAt DESC, n.id DESC",
            NotificationModel.class)
        .setFirstResult(offset)
        .setMaxResults(limit)
        .getResultList();
  }

  @Override
  public long count() {
    return entityManager.createQuery("SELECT COUNT(n) FROM NotificationModel n", Long.class).getSingleResult();
  }
}
