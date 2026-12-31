package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.model.Delivery;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class DeliveryRepository {

  @PersistenceContext
  private EntityManager entityManager;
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
  public boolean exists(UUID dealId, UUID botId, String channelExternalId) {
    return entityManager
        .createQuery("SELECT COUNT(d) FROM Delivery d WHERE d.deal.id = :deal AND d.botId = :bot "
            + "AND d.channelExternalId = :channel", Long.class)
        .setParameter("deal", dealId)
        .setParameter("bot", botId)
        .setParameter("channel", channelExternalId)
        .getSingleResult() > 0;
  }
  /** Most recent first, with the deal and the product already loaded. */
  public List<Delivery> findLatest(int offset, int limit) {
    return entityManager
        .createQuery("SELECT d FROM Delivery d JOIN FETCH d.deal deal JOIN FETCH deal.product "
            + "ORDER BY d.sentAt DESC, d.id DESC", Delivery.class)
        .setFirstResult(offset)
        .setMaxResults(limit)
        .getResultList();
  }
  public long count() {
    return entityManager.createQuery("SELECT COUNT(d) FROM Delivery d", Long.class).getSingleResult();
  }
}
