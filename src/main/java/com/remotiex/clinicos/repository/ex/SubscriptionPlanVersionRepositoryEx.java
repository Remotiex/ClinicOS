package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.SubscriptionPlanVersion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Custom ({@code Ex}) queries for {@link SubscriptionPlanVersion}. */
@Repository
public interface SubscriptionPlanVersionRepositoryEx extends JpaRepository<SubscriptionPlanVersion, Long> {
    /** What a clinic can choose on this day: the newest started version of each public package that we sell. */
    @Query(
        "select v from SubscriptionPlanVersion v join fetch v.plan p where p.isPublic = true and p.onSale = true and v.onSaleFrom <= :day " +
            "and not exists (select 1 from SubscriptionPlanVersion n where n.plan = p and n.onSaleFrom <= :day and n.versionNo > v.versionNo)"
    )
    List<SubscriptionPlanVersion> findOnSale(@Param("day") LocalDate day);

    List<SubscriptionPlanVersion> findByPlan_IdOrderByVersionNoDesc(Long planId);

    @Query("select v from SubscriptionPlanVersion v join fetch v.plan p where p.isPublic = true order by v.versionNo desc")
    List<SubscriptionPlanVersion> findPublic();

    @Query(
        "select s.planVersion.id as versionId, count(s) as clinics, sum(s.annualRevenue) as annualRevenue " +
            "from ClinicSubscription s where s.planVersion is not null group by s.planVersion.id"
    )
    List<VersionUse> use();

    interface VersionUse {
        Long getVersionId();
        long getClinics();
        BigDecimal getAnnualRevenue();
    }
}
