package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - DiscountService Unit Tests")
public class DiscountServiceTest {

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    @Test
    @DisplayName("TC_JU_10: Tinh gia khong giam (bien tren qty=4)")
    void testCalculateNoDiscount() {
        double finalPrice = discountService.calculateFinalPrice(100_000, 4, "");
        assertEquals(400_000.0, finalPrice, 0.01);
    }

    @Test
    @DisplayName("TC_JU_11: Tinh gia giam 5% theo so luong (bien duoi qty=5)")
    void testCalculateBulk5Percent() {
        double finalPrice = discountService.calculateFinalPrice(100_000, 5, "");
        assertEquals(475_000.0, finalPrice, 0.01);
    }

    @Test
    @DisplayName("TC_JU_12: Giam 10% so luong + ma SALE10 cham tran toi da 100.000d")
    void testCalculateBulk10PercentAndSale10MaxCap() {
        // subtotal = 2.000.000, afterBulk (10%) = 1.800.000, SALE10 = min(180.000, 100.000) = 100.000 => 1.700.000
        double finalPrice = discountService.calculateFinalPrice(200_000, 10, "SALE10");
        assertEquals(1_700_000.0, finalPrice, 0.01);
    }

    @Test
    @DisplayName("TC_JU_13: Ap ma VIP50K khi subtotal >= 500k nhung afterBulk < 500k (BR-DISC-03)")
    void testVip50kWhenAfterBulkBelowThreshold() {
        // Theo BR-DISC-03: subtotal = 500.000, afterBulk (giam 5%) = 475.000 < 500.000 -> khong duoc ap ma VIP50K
        double finalPrice = discountService.calculateFinalPrice(100_000, 5, "VIP50K");
        assertEquals(475_000.0, finalPrice, 0.01,
                "Theo BR-DISC-03, dieu kien >= 500.000 tinh tren afterBulk (475.000 < 500.000) nen khong duoc giam them");
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1, ''",
            "100000, 0, ''",
            "100000, 5, INVALID"
    })
    @DisplayName("TC_JU_14: Tinh gia that bai khi dau vao khong hop le")
    void testCalculateInvalidInputs(double unitPrice, int quantity, String coupon) {
        assertThrows(IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(unitPrice, quantity, coupon));
    }
}
