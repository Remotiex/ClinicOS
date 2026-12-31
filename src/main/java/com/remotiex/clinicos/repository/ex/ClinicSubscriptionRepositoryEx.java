package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.ClinicSubscription;
import com.remotiex.clinicos.domain.enumeration.MemberRole;
import com.remotiex.clinicos.domain.enumeration.PlanFeature;
import com.remotiex.clinicos.domain.enumeration.SubscriptionStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link ClinicSubscription}. */
@Repository
public interface ClinicSubscriptionRepositoryEx extends JpaRepository<ClinicSubscription, Long> {
    /** Every change takes this lock first, so a payment, the job and the team can't change one subscription at once. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ClinicSubscription s where s.clinic.id = :clinicId")
    Optional<ClinicSubscription> lockByClinic(@Param("clinicId") Long clinicId);

    Optional<ClinicSubscription> findOneByClinic_Id(Long clinicId);

    List<ClinicSubscription> findByClinic_IdIn(Collection<Long> clinicIds);

    /** Clinics whose cover ends before {@code horizon}, or whose next plan starts by {@code today}. */
    @Query(
        "select s.clinic.id from ClinicSubscription s where (s.status <> :closed and s.coveredUntil <= :horizon) " +
            "or s.nextPlanFrom <= :today order by s.id"
    )
    List<Long> clinicsToAdvance(
        @Param("closed") SubscriptionStatus closed,
        @Param("horizon") LocalDate horizon,
        @Param("today") LocalDate today
    );

    /** Clinics on any version of a package except one. */
    @Query(
        "select s from ClinicSubscription s join fetch s.clinic c where s.planVersion.plan.id = :planId " +
            "and s.planVersion.id <> :versionId order by c.name, c.id"
    )
    List<ClinicSubscription> findByPlan(@Param("planId") Long planId, @Param("versionId") Long versionId);

    /** Clinics whose version includes the feature, or, for {@code trying}, which have everything we sell. */
    @Query(
        "select count(s) from ClinicSubscription s where (s.planVersion is null and :trying = true) or exists " +
            "(select 1 from PlanEntitlement e where e.planVersion = s.planVersion and e.feature = :feature and e.enabled = true)"
    )
    long countIncluding(@Param("feature") PlanFeature feature, @Param("trying") boolean trying);

    /** A longer grace helps everyone at once. A shorter one waits for each clinic's next period. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ClinicSubscription s set s.graceDays = :days where s.graceDays < :days")
    int raiseGrace(@Param("days") int days);

    /** Clinics whose time has run out unpaid, with a saved card to charge. */
    @Query(
        "select s.clinic.id from ClinicSubscription s where s.status = :pastDue and exists " +
            "(select 1 from SubscriptionCard c where c.subscription = s and c.removedAt is null) order by s.id"
    )
    List<Long> clinicsToCharge(@Param("pastDue") SubscriptionStatus pastDue);

    /** Subscriptions of the clinics this person has the role in, newest first. */
    @Query(
        "select s from ClinicSubscription s where exists (select 1 from ClinicMember m where m.clinic = s.clinic " +
            "and m.userProfile.id = :profileId and m.role = :role) order by s.id desc"
    )
    List<ClinicSubscription> findByMember(@Param("profileId") Long profileId, @Param("role") MemberRole role);

    @Query(
        "select count(s) > 0 from ClinicSubscription s, ClinicMember m where s.clinic.id = :clinicId and m.clinic.id = :clinicId " +
            "and m.userProfile.internalUser.login = :login " +
            "and s.status = com.remotiex.clinicos.domain.enumeration.SubscriptionStatus.READ_ONLY " +
            "and m.status = com.remotiex.clinicos.domain.enumeration.MemberStatus.ACTIVE"
    )
    boolean isReadOnlyForMember(@Param("clinicId") Long clinicId, @Param("login") String login);
}
