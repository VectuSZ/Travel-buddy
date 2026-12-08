package pl.travelbuddy;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.UUID;

/**
 * Records a bell notification in the caller's transaction (stage 8 events).
 * Inactive recipients are skipped; the (recipient, eventKey, kind) key makes repeats a no-op.
 * Proposal events from V22 keep using their database trigger.
 */
@ApplicationScoped
public class NotificationService {
 @Inject EntityManager em;

 @Transactional(Transactional.TxType.MANDATORY)
 public boolean notify(UUID recipient, UUID tripId, UUID eventKey, String kind) {
  if (kind == null || !kind.matches("[a-z][a-z_]{1,47}")) throw new IllegalArgumentException("Invalid notification kind");
  return em.createNativeQuery("""
    INSERT INTO {h-schema}notifications(recipient,trip_id,event_key,kind)
    SELECT u.id,:trip,:event,:kind FROM {h-schema}users u
    WHERE u.id=:recipient AND u.status='ACTIVE' AND EXISTS (SELECT 1 FROM {h-schema}trips WHERE id=:trip)
    ON CONFLICT DO NOTHING
    """).setParameter("recipient", recipient).setParameter("trip", tripId)
    .setParameter("event", eventKey).setParameter("kind", kind).executeUpdate() == 1;
 }
}
