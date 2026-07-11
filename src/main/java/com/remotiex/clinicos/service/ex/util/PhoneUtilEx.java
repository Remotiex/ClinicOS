package com.remotiex.clinicos.service.ex.util;

import com.remotiex.clinicos.web.rest.errors.BadRequestAlertException;
import java.util.regex.Pattern;

/**
 * Egyptian mobile-number normalization for the onboarding / auth flows.
 *
 * <p>Produces a canonical, digits-only form ({@code 201XXXXXXXXX}) suitable for use as a JHipster
 * {@code User.login} (the login regex forbids '+'). Accepts common inputs: {@code +2010…},
 * {@code 002010…}, {@code 010…}, {@code 10…}, with spaces/dashes.
 */
public final class PhoneUtilEx {

    private static final Pattern NON_DIGITS = Pattern.compile("\\D");
    // Canonical Egyptian mobile: country 20 + '1' + operator digit (0=Vodafone,1=e&,2=Orange,5=WE) + 8 digits
    private static final Pattern CANONICAL = Pattern.compile("^201[0125]\\d{8}$");

    private PhoneUtilEx() {}

    public static String normalizeEgyptianMobile(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BadRequestAlertException("Phone number is required", "clinicOnboarding", "phonerequired");
        }
        String digits = NON_DIGITS.matcher(raw).replaceAll("");
        if (digits.startsWith("00")) {
            digits = digits.substring(2);
        }
        if (digits.length() == 11 && digits.startsWith("0")) {
            // local 01XXXXXXXXX -> drop leading 0, add country code
            digits = "20" + digits.substring(1);
        } else if (digits.length() == 10 && digits.startsWith("1")) {
            // 1XXXXXXXXX -> add country code
            digits = "20" + digits;
        }
        if (!CANONICAL.matcher(digits).matches()) {
            throw new BadRequestAlertException("Invalid Egyptian mobile number", "clinicOnboarding", "invalidphone");
        }
        return digits;
    }
}
