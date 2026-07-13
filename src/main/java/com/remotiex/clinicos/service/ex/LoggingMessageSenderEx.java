package com.remotiex.clinicos.service.ex;

import com.remotiex.clinicos.domain.ClinicMessage;
import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Placeholder transport until the Egyptian SMS aggregator / WhatsApp Business API is chosen.
 *
 * <p>It records the message as QUEUED and logs it. Crucially the receipt row, the ClinicMessage row and
 * the metering are all already created — so when the real sender lands, the anti-fraud path does not
 * change, and queued messages can be replayed.
 */
@Service
public class LoggingMessageSenderEx implements MessageSenderEx {

    private static final Logger LOG = LoggerFactory.getLogger(LoggingMessageSenderEx.class);

    @Override
    public void send(ClinicMessage message) {
        // QUEUED, not SENT: nothing actually left the building yet. Don't lie in the data.
        message.setStatus(MessageStatus.QUEUED);
        message.setCost(BigDecimal.ZERO);
        LOG.info(
            "[message:{}] purpose={} channel={} to={} params={} — QUEUED (no aggregator configured yet)",
            message.getId(),
            message.getPurpose(),
            message.getChannel(),
            message.getToPhone(),
            message.getParamsJson()
        );
    }
}
