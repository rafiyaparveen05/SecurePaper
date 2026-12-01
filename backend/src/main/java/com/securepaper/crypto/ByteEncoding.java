package com.securepaper.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Phase 0 practice: String -> bytes -> Base64 -> bytes -> String.
 *
 * Why this matters for SecurePaper: AES and Shamir work on byte[], not String.
 * Keys, shares and ciphertext are raw bytes. To store them in PostgreSQL or send
 * them over JSON we turn bytes into Base64 text, and back again.
 */
public class ByteEncoding {

    /** A record is an immutable data holder. Later: one Shamir share = index + bytes. */
    record Share(int index, byte[] data) {
        String toBase64() {
            return index + ":" + Base64.getEncoder().encodeToString(data);
        }
    }

    /** String -> bytes. Always name the charset; never rely on the platform default. */
    static byte[] toBytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    /** bytes -> Base64 text. */
    static String toBase64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    /** Base64 text -> bytes. Throws IllegalArgumentException if the text is not valid Base64. */
    static byte[] fromBase64(String base64) {
        return Base64.getDecoder().decode(base64);
    }

    /** bytes -> String. */
    static String toText(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /** Optional: a result that may be missing, without returning null. */
    static Optional<byte[]> tryFromBase64(String base64) {
        try {
            return Optional.of(fromBase64(base64));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public static void main(String[] args) {
        String original = args.length > 0 ? String.join(" ", args) : "SecurePaper: trust the mathematics";

        // 1. String -> bytes -> Base64 -> bytes -> String
        byte[] bytes = toBytes(original);
        String encoded = toBase64(bytes);
        byte[] decodedBytes = fromBase64(encoded);
        String roundTrip = toText(decodedBytes);

        System.out.println("Original      : " + original);
        System.out.println("Bytes         : " + Arrays.toString(bytes));
        System.out.println("Base64        : " + encoded);
        System.out.println("Round trip    : " + roundTrip);
        System.out.println("Same bytes?   : " + Arrays.equals(bytes, decodedBytes)); // never use == or equals() on arrays
        System.out.println("Same string?  : " + original.equals(roundTrip));

        // 2. String length vs byte length (non-ASCII takes more than 1 byte)
        String hindi = "परीक्षा";
        System.out.println("\n\"" + hindi + "\" has " + hindi.length() + " chars but "
                + toBytes(hindi).length + " UTF-8 bytes");

        // 3. List and Map
        List<String> words = List.of("paper", "key", "share");
        Map<String, String> encodedWords = new HashMap<>();
        for (String w : words) {
            encodedWords.put(w, toBase64(toBytes(w)));
        }
        System.out.println("\nEncoded words : " + encodedWords);

        // 4. record
        Share share = new Share(1, toBytes("demo-share"));
        System.out.println("Share record  : " + share.toBase64());

        // 5. Exceptions and Optional
        String bad = "not*valid*base64!";
        try {
            fromBase64(bad);
        } catch (IllegalArgumentException e) {
            System.out.println("\nCaught exception: " + e.getMessage());
        }
        System.out.println("Optional good : " + tryFromBase64(encoded).map(ByteEncoding::toText).orElse("<invalid>"));
        System.out.println("Optional bad  : " + tryFromBase64(bad).map(ByteEncoding::toText).orElse("<invalid>"));
    }
}
