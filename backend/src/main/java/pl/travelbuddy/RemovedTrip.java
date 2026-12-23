package pl.travelbuddy;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Trace of a trip deleted by its organizer (V27): title and content are filled only when moderation records concern it. */
@Entity @Table(name = "removed_trips")
public class RemovedTrip extends PanacheEntityBase {
 @Id @Column(name = "trip_id") public UUID tripId;
 @Column(name = "organizer_id", nullable = false) public UUID organizerId;
 @Column(length = 200) public String title;
 @Column(columnDefinition = "text") public String content;
 @Column(name = "published_at") public Instant publishedAt;
 @Column(name = "removed_at", nullable = false) public Instant removedAt;
}
