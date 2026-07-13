package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.BookingEvent;
import com.remotiex.clinicos.domain.UserProfile;
import com.remotiex.clinicos.domain.enumeration.ActorKind;
import com.remotiex.clinicos.domain.enumeration.BookingState;
import com.remotiex.clinicos.repository.BookingEventRepository;
import com.remotiex.clinicos.repository.search.BookingEventSearchRepository;
import java.time.Instant;
import org.springframework.stereotype.Component;

/**
 * Writes the booking audit trail. EVERY booking state change (and every queue-position change) must
 * record one of these — {@code booking_events} IS the audit trail for bookings, so a silent mutation
 * is a bug.
 */
@Component
public class BookingEventRecorderEx {

    private final BookingEventRepository bookingEventRepository;
    private final BookingEventSearchRepository bookingEventSearchRepository;
    private final AfterCommitExecutorEx afterCommit;

    public BookingEventRecorderEx(
        BookingEventRepository bookingEventRepository,
        BookingEventSearchRepository bookingEventSearchRepository,
        AfterCommitExecutorEx afterCommit
    ) {
        this.bookingEventRepository = bookingEventRepository;
        this.bookingEventSearchRepository = bookingEventSearchRepository;
        this.afterCommit = afterCommit;
    }

    /**
     * @param from null when the booking is being created.
     * @param actor null for {@code PATIENT} / {@code SYSTEM} actors (link bookings, expiry, auto no-show).
     */
    public BookingEvent record(Booking booking, BookingState from, BookingState to, ActorKind actorKind, UserProfile actor, String reason) {
        BookingEvent event = new BookingEvent()
            .clinic(booking.getClinic())
            .booking(booking)
            .fromState(from)
            .toState(to)
            .actorKind(actorKind)
            .actorUser(actor)
            .reason(reason)
            .at(Instant.now());
        bookingEventRepository.save(event);
        afterCommit.run(() -> bookingEventSearchRepository.index(event));
        return event;
    }
}
