package com.pranav.indiafin_api.service;

import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GstinTypoDetectionTest {

    private static final String CH = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String HOLDER = "PCHFATBLJG";
    // same pattern the controller uses for format-only validation
    private static final Pattern FORMAT = Pattern.compile(
            "^[0-9]{2}[A-Z]{3}[PCHFATBLJG][A-Z][0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$");

    // independent reference implementation of the official check-character algorithm
    private static char checkChar(String body) {
        int sum = 0;
        for (int i = 0; i < 14; i++) {
            int f = CH.indexOf(body.charAt(i)) * (i % 2 == 0 ? 1 : 2);
            sum += f / 36 + f % 36;
        }
        return CH.charAt((36 - sum % 36) % 36);
    }

    private static String randomValidGstin(Random r) {
        StringBuilder b = new StringBuilder(String.format("%02d", 1 + r.nextInt(37)));
        for (int i = 0; i < 3; i++) b.append((char) ('A' + r.nextInt(26)));
        b.append(HOLDER.charAt(r.nextInt(HOLDER.length())));
        b.append((char) ('A' + r.nextInt(26)));
        for (int i = 0; i < 4; i++) b.append((char) ('0' + r.nextInt(10)));
        b.append((char) ('A' + r.nextInt(26)));
        b.append(CH.charAt(1 + r.nextInt(35)));
        b.append('Z');
        return b.toString() + checkChar(b.toString());
    }

    @Test
    void checksumCatchesTyposThatPassFormatValidation() {
        Random r = new Random(42);
        int n = 100_000;
        int validRejected = 0;
        int subTotal = 0, subFormatPass = 0, subCaught = 0;
        int trTotal = 0, trFormatPass = 0, trCaught = 0;

        for (int k = 0; k < n; k++) {
            String g = randomValidGstin(r);
            if (!GstinChecksum.isValid(g)) validRejected++;

            // 1) single-character substitution (digit stays digit, letter stays letter)
            int i = r.nextInt(15);
            char c = g.charAt(i), d;
            do {
                d = Character.isDigit(c) ? (char) ('0' + r.nextInt(10)) : (char) ('A' + r.nextInt(26));
            } while (d == c);
            String sub = g.substring(0, i) + d + g.substring(i + 1);
            subTotal++;
            if (FORMAT.matcher(sub).matches()) {
                subFormatPass++;
                if (!GstinChecksum.isValid(sub)) subCaught++;
            }

            // 2) swap of two adjacent, different characters
            int j = r.nextInt(14);
            if (g.charAt(j) != g.charAt(j + 1)) {
                String tr = g.substring(0, j) + g.charAt(j + 1) + g.charAt(j) + g.substring(j + 2);
                trTotal++;
                if (FORMAT.matcher(tr).matches()) {
                    trFormatPass++;
                    if (!GstinChecksum.isValid(tr)) trCaught++;
                }
            }
        }

        System.out.printf("RESULT valid GSTINs wrongly rejected: %d of %d%n", validRejected, n);
        System.out.printf("RESULT substitution: %d typos, %d passed format-only (%.1f%%), checksum caught %d (%.2f%% of those)%n",
                subTotal, subFormatPass, 100.0 * subFormatPass / subTotal, subCaught, 100.0 * subCaught / subFormatPass);
        System.out.printf("RESULT swap: %d typos, %d passed format-only (%.1f%%), checksum caught %d (%.2f%% of those)%n",
                trTotal, trFormatPass, 100.0 * trFormatPass / trTotal, trCaught, 100.0 * trCaught / trFormatPass);

        assertEquals(0, validRejected);
        assertEquals(subFormatPass, subCaught);
    }
}
