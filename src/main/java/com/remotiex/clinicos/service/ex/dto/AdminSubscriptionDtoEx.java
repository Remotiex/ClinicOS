package com.remotiex.clinicos.service.ex.dto;

import com.remotiex.clinicos.domain.enumeration.SubscriptionEventType;
import java.time.Instant;
import java.util.List;

/** The owner's view plus the latest history, newest first. {@code neverPaid} decides whether a trial can be extended. */
public record AdminSubscriptionDtoEx(SubscriptionDtoEx subscription, boolean neverPaid, List<Event> history) {
    public record Event(Long id, SubscriptionEventType type, String detail, Instant at, String actor) {}
}
