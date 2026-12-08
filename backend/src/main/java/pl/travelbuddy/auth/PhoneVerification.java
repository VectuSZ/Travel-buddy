package pl.travelbuddy.auth;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "phone_verifications")
public class PhoneVerification extends PanacheEntityBase {
 @Id @Column(name = "user_id") public UUID userId;
 @Column(name = "pending_hmac", columnDefinition = "bytea") public byte[] pendingHmac;
 @Column(name = "pending_last2", columnDefinition = "bpchar(2)") public String pendingLast2;
 @Column(name = "code_hash", columnDefinition = "bytea") public byte[] codeHash;
 @Column(nullable = false) public short attempts;
 @Column(name = "expires_at") public Instant expiresAt;
 @Column(name = "verified_hmac", columnDefinition = "bytea") public byte[] verifiedHmac;
 @Column(name = "verified_last2", columnDefinition = "bpchar(2)") public String verifiedLast2;
 @Column(name = "verified_at") public Instant verifiedAt;
 @Column(name = "updated_at", nullable = false) public Instant updatedAt;
}
