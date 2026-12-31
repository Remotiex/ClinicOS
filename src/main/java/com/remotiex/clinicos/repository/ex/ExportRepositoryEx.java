package com.remotiex.clinicos.repository.ex;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.domain.enumeration.PaymentMethod;
import com.remotiex.clinicos.domain.enumeration.TransactionKind;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** The rows of the owner's CSV files. Only the needed columns are read, since a file can hold a year. */
@Repository
public interface ExportRepositoryEx extends JpaRepository<Clinic, Long> {
    @Query(
        "select p.id as id, p.fileNumber as fileNumber, p.fullName as name, a.phone as phone, p.birthYear as birthYear, " +
            "p.gender as gender, a.isBlocked as blocked, a.blockReason as blockReason " +
            "from PatientProfile p join p.account a where p.clinic.id = :clinicId order by p.id"
    )
    List<PatientRow> patients(@Param("clinicId") Long clinicId);

    @Query(
        "select b.id as id, s.date as date, s.startTime as shiftStart, b.queueNumber as queueNumber, p.fullName as patient, " +
            "a.phone as phone, u.fullName as doctor, b.state as state from Booking b join b.shiftInstance s join b.profile p " +
            "join b.account a join s.doctorMember d join d.userProfile u " +
            "where b.clinic.id = :clinicId and s.date between :from and :to order by s.date, s.id, b.queueNumber, b.id"
    )
    List<VisitRow> visits(@Param("clinicId") Long clinicId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(
        "select l.booking.id as bookingId, i.nameAr as service, l.priceAtTime as price, l.discount as discount " +
            "from BookingLine l join l.serviceItem i where l.clinic.id = :clinicId " +
            "and l.booking.shiftInstance.date between :from and :to order by l.id"
    )
    List<LineRow> lines(@Param("clinicId") Long clinicId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** By the day of the visit, as on the owner's dashboard. A cancelled payment is in it with 0. */
    @Query(
        "select y.id as id, b.id as bookingId, s.date as date, t.at as at, p.fullName as patient, a.phone as phone, " +
            "u.fullName as doctor, y.method as method, y.amount as amount, v.fullName as recordedBy, " +
            "(select max(r.receiptNo) from Receipt r where r.payment = y) as receiptNo " +
            "from Payment y join y.booking b join b.shiftInstance s join b.profile p join b.account a " +
            "join s.doctorMember d join d.userProfile u left join y.transaction t left join y.verifiedBy v " +
            "where y.clinic.id = :clinicId and s.date between :from and :to order by s.date, y.id"
    )
    List<PaymentRow> payments(@Param("clinicId") Long clinicId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** The same entries as the settlement screen, for every doctor. */
    @Query(
        "select e.id as id, t.at as at, u.fullName as doctor, t.kind as kind, b.id as bookingId, e.amount as amount, e.memo as memo " +
            "from LedgerEntry e join e.transaction t join e.account c join c.doctorMember d join d.userProfile u " +
            "left join t.booking b where e.clinic.id = :clinicId " +
            "and c.type = com.remotiex.clinicos.domain.enumeration.LedgerAccountType.DOCTOR_PAYABLE " +
            "and t.at >= :from and t.at < :to order by d.id, t.at, e.id"
    )
    List<SettlementRow> settlements(@Param("clinicId") Long clinicId, @Param("from") Instant from, @Param("to") Instant to);

    interface PatientRow {
        Long getId();
        String getFileNumber();
        String getName();
        String getPhone();
        Integer getBirthYear();
        String getGender();
        Boolean getBlocked();
        String getBlockReason();
    }

    interface VisitRow {
        Long getId();
        LocalDate getDate();
        String getShiftStart();
        Integer getQueueNumber();
        String getPatient();
        String getPhone();
        String getDoctor();
        BookingState getState();
    }

    interface LineRow {
        Long getBookingId();
        String getService();
        BigDecimal getPrice();
        BigDecimal getDiscount();
    }

    interface PaymentRow {
        Long getId();
        Long getBookingId();
        LocalDate getDate();
        Instant getAt();
        String getPatient();
        String getPhone();
        String getDoctor();
        PaymentMethod getMethod();
        BigDecimal getAmount();
        String getRecordedBy();
        Long getReceiptNo();
    }

    interface SettlementRow {
        Long getId();
        Instant getAt();
        String getDoctor();
        TransactionKind getKind();
        Long getBookingId();
        BigDecimal getAmount();
        String getMemo();
    }
}
