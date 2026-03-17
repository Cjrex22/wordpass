package com.passstrength.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Estimates brute-force crack time for a password under 3 attack scenarios.
 * Formula: Time = (charsetSize ^ length) / 2 / guessesPerSecond
 */
public class CrackTimeEstimator {

    private static final long ONLINE_RATE      = 10L;                 // 10/s
    private static final long OFFLINE_RATE     = 1_000_000_000L;     // 1 billion/s
    private static final long GPU_RATE         = 10_000_000_000L;    // 10 billion/s

    /**
     * Returns a map of scenario name → human-readable crack time.
     */
    public Map<String, String> estimate(String password, int charsetSize) {
        Map<String, String> times = new LinkedHashMap<>();
        if (password == null || password.isEmpty() || charsetSize == 0) {
            times.put("Online", "Instant");
            times.put("Offline (bcrypt)", "Instant");
            times.put("GPU (MD5)", "Instant");
            return times;
        }

        int len = password.length();
        // keyspace = charsetSize ^ len
        BigDecimal keyspace = BigDecimal.valueOf(charsetSize).pow(len, MathContext.DECIMAL128);
        BigDecimal half = keyspace.divide(BigDecimal.TWO, MathContext.DECIMAL128);

        times.put("Online",         humanize(half, ONLINE_RATE));
        times.put("Offline (bcrypt)", humanize(half, OFFLINE_RATE));
        times.put("GPU (MD5)",      humanize(half, GPU_RATE));
        return times;
    }

    private String humanize(BigDecimal halfKeyspace, long rate) {
        BigDecimal rateD = BigDecimal.valueOf(rate);
        BigDecimal seconds = halfKeyspace.divide(rateD, MathContext.DECIMAL128);

        // Convert to the most useful time unit
        double sec = seconds.doubleValue();
        if (sec < 1)             return "Instantly";
        if (sec < 60)            return String.format("%.0f seconds", sec);
        if (sec < 3600)          return String.format("%.1f minutes", sec / 60);
        if (sec < 86400)         return String.format("%.1f hours", sec / 3600);
        if (sec < 2592000)       return String.format("%.1f days", sec / 86400);
        if (sec < 31536000)      return String.format("%.1f months", sec / 2592000);
        if (sec < 3.154e9)       return String.format("%.1f years", sec / 31536000);
        if (sec < 3.154e12)      return String.format("%.1f centuries", sec / 3.154e9);
        if (sec < 3.154e15)      return String.format("%.1f millennia", sec / 3.154e12);

        // For astronomical numbers use BigDecimal
        BigDecimal centuries = seconds.divide(BigDecimal.valueOf((long)3.154e9), new MathContext(3));
        return formatBigDecimal(centuries) + " centuries";
    }

    private String formatBigDecimal(BigDecimal val) {
        // Use scientific notation for very large numbers
        double d = val.doubleValue();
        if (Double.isInfinite(d) || d > 1e18) {
            return val.toEngineeringString();
        }
        return String.format("%.2e", d);
    }
}
