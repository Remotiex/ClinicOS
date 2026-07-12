package com.remotiex.clinicos.web.rest.ex.vm;

import jakarta.validation.constraints.NotBlank;

/**
 * Publish a new version of the clinic booking policy. {@code contentJson} is the structured policy
 * (prepay / no-show / cancel / refund / arrival rules) as a JSON string; the client owns its shape.
 */
public class ClinicPolicyVM {

    @NotBlank
    private String contentJson;

    public String getContentJson() {
        return contentJson;
    }

    public void setContentJson(String contentJson) {
        this.contentJson = contentJson;
    }
}
