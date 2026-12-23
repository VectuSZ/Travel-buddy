package pl.travelbuddy.auth;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AccountDeletion {
    @Inject SessionService sessions;
    @Inject EntityManager em;

    @Inject Passwords passwords;
    @Inject DataClock clock;
    @org.eclipse.microprofile.config.inject.ConfigProperty(name="privacy.reauthentication-seconds", defaultValue="300") long confirmationSeconds;

    Session session(String token) {
        User user=sessions.require(token);
        em.refresh(user, LockModeType.PESSIMISTIC_WRITE);
        if (!"ACTIVE".equals(user.status)) throw new AuthProblem(401,"UNAUTHENTICATED");
        Session session=Session.find("tokenHash",Tokens.hash(token)).firstResult();
        if(session==null || !session.expiresAt.isAfter(clock.now())) throw new AuthProblem(401,"UNAUTHENTICATED");
        return session;
    }
    @Transactional public void confirmPassword(String token,String password) {
        Session s=session(token);
        if(!passwords.verify(password,s.user.passwordHash)) throw new AuthProblem(401,"INVALID_CREDENTIALS");
        s.deletionConfirmedUntil=clock.now().plusSeconds(confirmationSeconds);
    }
    @Transactional public void confirmGoogle(String token,String issuer,String subject) {
        Session s=session(token);
        if(AuthIdentity.count("user.id = ?1 and issuer = ?2 and subject = ?3",s.user.id,issuer,subject)!=1)
            throw new AuthProblem(403,"GOOGLE_IDENTITY_MISMATCH");
        s.deletionConfirmedUntil=clock.now().plusSeconds(confirmationSeconds);
    }
    @Transactional public void request(String token) {
        Session s=session(token);
        if(s.deletionConfirmedUntil==null || !s.deletionConfirmedUntil.isAfter(clock.now()))
            throw new AuthProblem(403,"REAUTHENTICATION_REQUIRED");
        User user=s.user;
        // Stage 7A re-acceptance (gap 4): the last active ADMIN cannot delete the account. Admin rows are locked
        // in id order so two admins deleting at the same time cannot both pass the check.
        if("ADMIN".equals(user.role)) {
            java.util.List<?> admins=em.createNativeQuery("SELECT id FROM {h-schema}users WHERE role='ADMIN' AND status='ACTIVE' ORDER BY id FOR UPDATE").getResultList();
            if(admins.stream().noneMatch(a->!user.id.equals(a))) throw new AuthProblem(409,"LAST_ADMIN");
        }
        user.status="DELETION_PENDING"; user.updatedAt=clock.now();
        em.createNativeQuery("INSERT INTO {h-schema}deletion_jobs(user_id,requested_at) VALUES (:id,:now)")
            .setParameter("id",user.id).setParameter("now",clock.now()).executeUpdate();
        pl.travelbuddy.TripApplication.update(
            "status = 'WITHDRAWN', updatedAt = ?1 where applicantId = ?2 and status in ('ACCEPTED','PENDING')",
            user.updatedAt, user.id);
        Session.delete("user",user);
    }
    @Transactional public void erase(java.util.UUID id) {
        User user=User.findById(id,LockModeType.PESSIMISTIC_WRITE);
        if(user==null) return;
        if(!"DELETION_PENDING".equals(user.status)) throw new IllegalStateException("Account is not pending deletion");
        // Free text cannot be reliably anonymized: remove it completely on records about the person or their trips.
        // Trips the person deleted earlier (V27) count as theirs; their trace itself goes with the account (FK).
        String theirTrips="target_trip_id IN (SELECT id FROM {h-schema}trips WHERE organizer_id = :id) OR removed_trip_id IN (SELECT trip_id FROM {h-schema}removed_trips WHERE organizer_id = :id)";
        String about="target_user_id = :id OR "+theirTrips;
        String byReporter="reporter_id = :id OR lower(reporter_email) = (SELECT lower(email) FROM {h-schema}users WHERE id = :id)";
        // Audit entries stay (minimized) until moderation retention removes them.
        execute("UPDATE {h-schema}moderation_actions SET reason = '[removed]', admin_id = NULL, target_user_id = NULL, target_trip_id = NULL, removed_trip_id = NULL "
                + "WHERE admin_id = :id OR "+about+" "
                + "OR report_id IN (SELECT id FROM {h-schema}reports WHERE "+about+")",id);
        // Stage 7A re-acceptance (gap 2): when the person only filed the report, remove their identity and text
        // but keep the link to a target that still exists, so moderators can still act on it.
        execute("UPDATE {h-schema}moderation_actions SET reason = '[removed]' "
                + "WHERE report_id IN (SELECT id FROM {h-schema}reports WHERE "+byReporter+")",id);
        // Stage 7A acceptance remark (03.5): reports about the deleted person or their trips cannot be acted on,
        // so they are deleted instead of staying as "target removed" (audit rows keep report_id = NULL via FK).
        execute("DELETE FROM {h-schema}reports WHERE "+about,id);
        // A deleted moderator's decisions keep their targets; only the moderator link and free text go.
        execute("UPDATE {h-schema}reports SET resolved_by = NULL, resolution_reason = CASE WHEN resolution_reason IS NULL THEN NULL ELSE '[removed]' END "
                + "WHERE resolved_by = :id",id);
        execute("UPDATE {h-schema}reports SET reporter_id = NULL, reporter_name = NULL, reporter_email = NULL, description = '[removed]', "
                + "resolution_reason = CASE WHEN resolution_reason IS NULL THEN NULL ELSE '[removed]' END WHERE "+byReporter,id);
        execute("DELETE FROM {h-schema}applications WHERE applicant_id = :id "
                + "OR trip_id IN (SELECT id FROM {h-schema}trips WHERE organizer_id = :id)", user.id);
        execute("DELETE FROM {h-schema}trips WHERE organizer_id = :id", user.id);
        execute("DELETE FROM {h-schema}users WHERE id = :id", user.id);
        em.clear();
    }

    private void execute(String sql, java.util.UUID id) {
        em.createNativeQuery(sql).setParameter("id", id).executeUpdate();
    }
}
