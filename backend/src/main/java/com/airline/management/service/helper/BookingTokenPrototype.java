package com.airline.management.service.helper;

import com.airline.management.constant.Constant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Prototype-scoped bean created fresh on every Spring @Lookup or ObjectProvider call.
 * Demonstrates why a singleton service uses @Lookup when it needs per-request state.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class BookingTokenPrototype {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final String prototypeInstanceId;
    private final String generatedAt;

    public BookingTokenPrototype() {
        this.prototypeInstanceId = UUID.randomUUID().toString().substring(0, 8);
        this.generatedAt = LocalDateTime.now().format(TS_FORMAT);
    }

    public String generatePnr() {
        int number = ThreadLocalRandom.current().nextInt(Constant.PNR_RANDOM_BOUND)
                + Constant.PNR_RANDOM_OFFSET;
        return Constant.PNR_PREFIX + number;
    }

    public String generateTicketNumber() {
        int number = ThreadLocalRandom.current().nextInt(Constant.TICKET_RANDOM_BOUND)
                + Constant.TICKET_RANDOM_OFFSET;
        return Constant.TICKET_PREFIX + number;
    }

    public String generateCancellationNumber() {
        int number = ThreadLocalRandom.current().nextInt(Constant.CANCEL_RANDOM_BOUND)
                + Constant.CANCEL_RANDOM_OFFSET;
        return String.valueOf(number);
    }

    public String getPrototypeInstanceId() {
        return prototypeInstanceId;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }
}
