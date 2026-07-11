package com.remotiex.clinicos.web.rest.ex.vm;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Same shape as JHipster's authenticate response: {@code { "id_token": "..." }}.
 */
public record JwtResponseEx(@JsonProperty("id_token") String idToken) {}
