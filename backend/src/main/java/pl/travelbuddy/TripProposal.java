package pl.travelbuddy;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="trip_proposals")
public class TripProposal extends PanacheEntityBase {
 @Id @Column(name="trip_id") public UUID tripId;
 public UUID revision;
 @Column(name="base_version") public int baseVersion;
 public String outcome="invalidated";
 public String changes;
 @Column(columnDefinition="uuid[]") public UUID[] photos;
}
