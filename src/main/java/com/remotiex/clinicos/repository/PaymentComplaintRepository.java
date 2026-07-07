package com.remotiex.clinicos.repository;

import com.remotiex.clinicos.domain.PaymentComplaint;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the PaymentComplaint entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaymentComplaintRepository extends JpaRepository<PaymentComplaint, Long> {}
