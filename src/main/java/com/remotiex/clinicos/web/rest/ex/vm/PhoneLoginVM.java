package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Login by phone + password. The phone may be in any common Egyptian format; the server normalizes
 * it to the canonical login before authenticating (unlike {@code /api/authenticate}, which requires
 * the exact stored login).
 */
public class PhoneLoginVM {

    @NotBlank
    @Size(max = 30)
    private String phone;

    @NotBlank
    @Size(max = 100)
    private String password;

    private boolean rememberMe;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}
