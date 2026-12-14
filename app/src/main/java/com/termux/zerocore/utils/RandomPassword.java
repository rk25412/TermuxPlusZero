package com.termux.zerocore.utils;

import java.security.SecureRandom;

/** Generates short passwords that are easy to read off the phone and type elsewhere. */
public final class RandomPassword {
    // No 0/o, 1/l/i: 31 symbols, 10 characters is about 49 bits.
    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789";
    private static final int LENGTH = 10;

    private RandomPassword() {
    }

    public static String generate() {
        SecureRandom random = new SecureRandom();
        StringBuilder builder = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            builder.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return builder.toString();
    }
}
