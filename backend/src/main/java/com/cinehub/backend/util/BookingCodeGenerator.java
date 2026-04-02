package com.cinehub.backend.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class BookingCodeGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    private BookingCodeGenerator() {
    }

    public static String bookingReference() {
        return "CH" + LocalDateTime.now().format(FORMATTER) + randomDigits(4);
    }

    public static String ticketCode() {
        return "TKT" + randomDigits(8);
    }

    public static String otp() {
        return randomDigits(6);
    }

    private static String randomDigits(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            builder.append(SECURE_RANDOM.nextInt(10));
        }
        return builder.toString();
    }
}

