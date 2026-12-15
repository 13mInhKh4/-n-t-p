package com.demo.junit;

import com.demo.service.TicketPricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketPricingServiceTest {

    private TicketPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new TicketPricingService();
    }

    @ParameterizedTest
    @CsvSource({
            "100000, 3, 300000",
            "100000, 4, 360000",
            "100000, 7, 630000",
            "100000, 8, 680000"
    })
    @DisplayName("TC_JU_12: Tính tổng vé theo bậc số lượng (0%, 10%, 15%)")
    void testBulkDiscountTiers(double price, int quantity, double expected) {
        assertEquals(expected, pricingService.calculateTotal(price, quantity, null));
        assertThrows(IllegalArgumentException.class, () -> pricingService.calculateTotal(0, 1, null));
        assertThrows(IllegalArgumentException.class, () -> pricingService.calculateTotal(100000, 0, null));
    }

    @Test
    @DisplayName("TC_JU_13: Khuyến mãi POPCORN20 áp dụng đúng ngưỡng 400.000 và trần 150.000")
    void testPromoPopcorn20CapAndMin() {
        // 1.000.000 * 20% = 200.000 -> bị giới hạn trần 150.000 => còn 850.000
        assertEquals(850000, pricingService.calculateTotal(1000000, 1, "POPCORN20"));
        // Dưới ngưỡng 400.000 -> không giảm thêm
        assertEquals(300000, pricingService.calculateTotal(100000, 3, "POPCORN20"));
        // Mã không hợp lệ -> ném IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> pricingService.calculateTotal(100000, 2, "INVALID"));
    }

    @Test
    @DisplayName("TC_JU_14: Khuyến mãi MEMBER10 áp dụng đúng trần tối đa 80.000 (BR-PRICE-03)")
    void testPromoMember10Cap() {
        // 1.000.000 * 10% = 100.000 -> theo BR-PRICE-03 trần tối đa 80.000 => kỳ vọng 920.000
        assertEquals(920000, pricingService.calculateTotal(1000000, 1, "MEMBER10"));
    }
}
