package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Edit a patient profile's own fields (name, birth year, gender, file number). Does not move the
 * profile to a different account/phone — that's a bigger operation (merging families) this endpoint
 * deliberately doesn't do.
 */
public class UpdatePatientProfileVM {

    @NotBlank
    @Size(max = 120)
    private String fullName;

    private Integer birthYear;

    @Size(max = 10)
    private String gender;

    @Size(max = 40)
    private String fileNumber;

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
}
