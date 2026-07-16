package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/**
 * Quick-create a patient profile. The account (phone) is found-or-created for this clinic, then the
 * profile (the person) is added to it — so booking a second child on the same phone just posts again
 * with the same phone and a different name.
 */
public class CreatePatientVM {

    @NotBlank
    @Size(max = 30)
    private String phone;

    @NotBlank
    @Size(max = 100)
    private String fullName;

    private Integer birthYear;

    @Size(max = 10)
    private String gender;

    /** The clinic's own patient file/registry number (e.g. "رقم الملف"). Optional, clinic-assigned. */
    @Size(max = 40)
    private String fileNumber;

    /** Offline idempotency key (generated on the device). Re-posting the same clientId is a no-op. */
    private UUID clientId;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getBirthYear() {
        return birthYear;
    }

    public void setBirthYear(Integer birthYear) {
        this.birthYear = birthYear;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getFileNumber() {
        return fileNumber;
    }

    public void setFileNumber(String fileNumber) {
        this.fileNumber = fileNumber;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }
}
