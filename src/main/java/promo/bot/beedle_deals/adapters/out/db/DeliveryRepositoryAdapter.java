package promo.bot.beedle_deals.adapters.out.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;
import promo.bot.beedle_deals.core.domain.Delivery;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.ports.DeliveryRepositoryPort;

import java.util.List;
import java.util.UUID;

@Repository
public class DeliveryRepositoryAdapter implements DeliveryRepositoryPort {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public Delivery save(Delivery delivery) {
    try {
      entityManager.persist(delivery);
      // Flush now so that a concurrent duplicate fails here, before anything is posted.
      entityManager.flush();
    } catch (ConstraintViolationException e) {
      throw new AlreadyExistsException("This deal is already being sent to this channel");
    }
    return delivery;
  }

  @Override
  public boolean exists(UUID dealId, UUID botId, String channelExternalId) {
    return entityManager
        .createQuery("SELECT COUNT(d) FROM Delivery d WHERE d.deal.id = :deal AND d.botId = :bot "
            + "AND d.channelExternalId = :channel", Long.class)
        .setParameter("deal", dealId)
        .setParameter("bot", botId)
        .setParameter("channel", channelExternalId)
        .getSingleResult() > 0;
  }

  @Override
  public List<Delivery> findLatest(int offset, int limit) {
    return entityManager
        .createQuery("SELECT d FROM Delivery d JOIN FETCH d.deal deal JOIN FETCH deal.product "
            + "ORDER BY d.sentAt DESC, d.id DESC", Delivery.class)
        .setFirstResult(offset)
        .setMaxResults(limit)
        .getResultList();
  }

  @Override
  public long count() {
    return entityManager.createQuery("SELECT COUNT(d) FROM Delivery d", Long.class).getSingleResult();
  }
}
