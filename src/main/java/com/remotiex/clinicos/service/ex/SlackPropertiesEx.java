package com.remotiex.clinicos.service.ex;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Where the ClinicOS team reads about sign-ups and subscription payments. Without an address nothing is sent.
 *
 * @param webhookUrl an incoming webhook of one Slack channel. Anyone who has it can post there, so it is a secret.
 */
@ConfigurationProperties("slack")
public record SlackPropertiesEx(String webhookUrl) {
    public SlackPropertiesEx {
        webhookUrl = webhookUrl == null ? "" : webhookUrl.trim();
        if (!webhookUrl.isEmpty() && !webhookUrl.startsWith("https://") && !webhookUrl.startsWith("http://localhost:")) {
            throw new IllegalStateException("slack.webhook-url must start with https://");
        }
    }

    public boolean enabled() {
        return !webhookUrl.isEmpty();
    }

    /** Without the address, in case the settings are ever logged. */
    @Override
    public String toString() {
        return "SlackPropertiesEx[enabled=" + enabled() + "]";
    }
}
