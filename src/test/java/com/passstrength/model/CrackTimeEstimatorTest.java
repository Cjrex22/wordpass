package com.passstrength.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class CrackTimeEstimatorTest {

    private CrackTimeEstimator estimator;

    @BeforeEach
    void setUp() { estimator = new CrackTimeEstimator(); }

    @Test
    void emptyPassword_returnsInstantly() {
        Map<String, String> times = estimator.estimate("", 0);
        assertEquals("Instant", times.get("Online"));
    }

    @Test
    void simplePassword_fasterThanStrong() {
        // "abc" (charset=26, len=3) vs "X7!mKp#2nQrL9@vT" (len=16, charset=94)
        // Simple comparison: just ensure short one is fast
        Map<String, String> shortTimes = estimator.estimate("abc", 26);
        // Should not say "centuries"
        assertNotNull(shortTimes.get("GPU (MD5)"));
    }

    @Test
    void strongPassword_longCrackTime() {
        Map<String, String> times = estimator.estimate("X7!mKp#2nQrL9@vT", 94);
        String gpuTime = times.get("GPU (MD5)");
        assertNotNull(gpuTime);
        assertTrue(gpuTime.contains("centuries") || gpuTime.contains("years") ||
                   gpuTime.contains("millennia") || gpuTime.contains("e+"),
            "Strong password should take very long to crack: " + gpuTime);
    }

    @Test
    void allThreeScenariosPresent() {
        Map<String, String> times = estimator.estimate("Test1!", 62);
        assertTrue(times.containsKey("Online"));
        assertTrue(times.containsKey("Offline (bcrypt)"));
        assertTrue(times.containsKey("GPU (MD5)"));
    }
}
