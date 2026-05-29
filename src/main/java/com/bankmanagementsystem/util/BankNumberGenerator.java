package com.bankmanagementsystem.util;

import java.security.SecureRandom;

public final class BankNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private BankNumberGenerator() {
    }

    public static String accountNumber() {
        StringBuilder builder = new StringBuilder("10");
        for (int index = 0; index < 10; index++) {
            builder.append(RANDOM.nextInt(10));
        }
        return builder.toString();
    }

    public static String referenceNumber() {
        StringBuilder builder = new StringBuilder("TXN");
        for (int index = 0; index < 12; index++) {
            builder.append(RANDOM.nextInt(10));
        }
        return builder.toString();
    }
}
