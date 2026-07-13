package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.BookingServiceEx;
import com.remotiex.clinicos.service.ex.CheckoutServiceEx;
import com.remotiex.clinicos.service.ex.QueueServiceEx;
import com.remotiex.clinicos.service.ex.dto.BookingDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.CancelBookingVM;
import com.remotiex.clinicos.web.rest.ex.vm.CreateBookingVM;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Booking + the live-queue actions. Every action is guarded by the booking state machine and writes a
 * BookingEvent (the audit trail).
 *
 * <p>Queue order: {@code check-in → call → serve → done}. "serve" advances the queue WITHOUT payment —
 * money is settled at "done".
 */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/bookings")
public class BookingResourceEx {

    private final BookingServiceEx bookingService;
    private final QueueServiceEx queueService;
    private final CheckoutServiceEx checkoutService;

    public BookingResourceEx(BookingServiceEx bookingService, QueueServiceEx queueService, CheckoutServiceEx checkoutService) {
        this.bookingService = bookingService;
        this.queueService = queueService;
        this.checkoutService = checkoutService;
    }

    /** 409 = shift full (offer the waitlist). 400 duplicatebooking = same patient already in this shift. */
    @PostMapping
    public ResponseEntity<BookingDtoEx> create(@PathVariable Long clinicId, @Valid @RequestBody CreateBookingVM vm) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(clinicId, vm));
    }

    @PostMapping("/{bookingId}/check-in")
    public BookingDtoEx checkIn(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return queueService.checkIn(clinicId, bookingId);
    }

    /** Doctor taps "next" — CHECKED_IN → IN_ROOM. */
    @PostMapping("/{bookingId}/call")
    public BookingDtoEx call(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return queueService.callIn(clinicId, bookingId);
    }

    /** IN_ROOM → SERVED. Never blocked by payment. */
    @PostMapping("/{bookingId}/serve")
    public BookingDtoEx serve(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return queueService.serve(clinicId, bookingId);
    }

    /**
     * SERVED → DONE (checkout). If the bill isn't fully paid, the remainder is posted as a RECEIVABLE
     * against the patient — a walkout still closes the visit, it never sticks in the queue.
     */
    @PostMapping("/{bookingId}/done")
    public BookingDtoEx done(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return checkoutService.checkout(clinicId, bookingId);
    }

    /** Stepped out: stays CHECKED_IN, number unchanged, moved to the back. */
    @PostMapping("/{bookingId}/skip")
    public BookingDtoEx skip(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return queueService.skip(clinicId, bookingId);
    }

    /** Came back: put ahead of everyone still waiting. */
    @PostMapping("/{bookingId}/return")
    public BookingDtoEx returnToQueue(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return queueService.returnToQueue(clinicId, bookingId);
    }

    @PostMapping("/{bookingId}/cancel")
    public BookingDtoEx cancel(@PathVariable Long clinicId, @PathVariable Long bookingId, @Valid @RequestBody CancelBookingVM vm) {
        return queueService.cancel(clinicId, bookingId, vm);
    }

    @PostMapping("/{bookingId}/no-show")
    public BookingDtoEx noShow(@PathVariable Long clinicId, @PathVariable Long bookingId) {
        return queueService.noShow(clinicId, bookingId);
    }
}
