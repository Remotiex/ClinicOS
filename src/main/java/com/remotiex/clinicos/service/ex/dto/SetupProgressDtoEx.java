package com.remotiex.clinicos.service.ex.dto;

/**
 * What the owner has set up so far, worked out from what exists.
 *
 * @param ownerTreats the owner is one of the doctors
 * @param otherDoctors there is a doctor besides the owner, so pay agreements are needed
 * @param pay every doctor but the owner has a pay agreement
 * @param ready a patient can be booked and their payment recorded
 * @param contact the clinic has an address and a phone
 * @param booked somebody was booked, ever
 * @param paid a payment was recorded, ever
 */
public record SetupProgressDtoEx(
    boolean ownerTreats,
    boolean otherDoctors,
    boolean doctors,
    boolean prices,
    boolean pay,
    boolean workingDays,
    boolean ready,
    boolean receptionist,
    boolean contact,
    boolean policy,
    boolean booked,
    boolean paid
) {}
