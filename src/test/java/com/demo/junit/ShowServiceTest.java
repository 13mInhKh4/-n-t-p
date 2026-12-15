package com.demo.junit;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;
import com.demo.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShowServiceTest {

    private ShowService showService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        showService = new ShowService();
    }

    @Test
    @DisplayName("TC_JU_06: Tạo suất chiếu hợp lệ và chuẩn hóa mã/tên phim")
    void testCreateValidShow() {
        MovieShow created = showService.create("  mv-099 ", "  Dune 2  ", 120000, 100, " Sci-Fi ");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("MV-099", created.getCode());
        assertEquals("Dune 2", created.getTitle());
        assertEquals(120000, created.getTicketPrice());
        assertEquals(100, created.getSeats());
        assertEquals("Sci-Fi", created.getGenre());
    }

    @Test
    @DisplayName("TC_JU_07: Kiểm tra giá trị biên giá vé và số ghế trống")
    void testBoundaryPriceAndSeats() {
        MovieShow zeroSeats = showService.create("MV-090", "Zero Seats", 1, 0, "Drama");
        assertEquals(0, zeroSeats.getSeats());

        MovieShow maxSeats = showService.create("MV-091", "Max Seats", 5_000_000, 500, "Drama");
        assertEquals(500, maxSeats.getSeats());
        assertEquals(5_000_000, maxSeats.getTicketPrice());

        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-092", "Bad Price 0", 0, 10, "Drama"));
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-093", "Bad Price Max", 5_000_001, 10, "Drama"));
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-094", "Bad Seats Neg", 50000, -1, "Drama"));
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-095", "Bad Seats Over", 50000, 501, "Drama"));
    }

    @Test
    @DisplayName("TC_JU_08: Tạo suất chiếu trùng mã ném IllegalArgumentException")
    void testCreateDuplicateCode() {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("mv-001", "Duplicate Show", 90000, 50, "Action"));
    }

    @Test
    @DisplayName("TC_JU_09: Cập nhật giữ nguyên mã của chính bản ghi")
    void testUpdateKeepOwnCode() {
        MovieShow existing = showService.findById(1);
        assertNotNull(existing);
        MovieShow updated = showService.update(1, existing.getCode(), "Updated Title", 110000, 80, "Action");
        assertEquals(1, updated.getId());
        assertEquals(existing.getCode(), updated.getCode());
        assertEquals("Updated Title", updated.getTitle());
    }

    @Test
    @DisplayName("TC_JU_10: Cập nhật hoặc xóa ID không tồn tại ném IllegalArgumentException")
    void testUpdateAndDeleteNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> showService.update(999999, "MV-999", "No Show", 80000, 10, "Action"));
        assertThrows(IllegalArgumentException.class,
                () -> showService.delete(999999));
    }

    @Test
    @DisplayName("TC_JU_11: Tìm kiếm suất chiếu với từ khóa rỗng, mã và thể loại")
    void testSearchShows() {
        List<MovieShow> all = showService.findAll();
        assertEquals(all.size(), showService.search(null).size());
        assertEquals(all.size(), showService.search("   ").size());

        List<MovieShow> byCode = showService.search("mv-001");
        assertEquals(1, byCode.size());
        assertEquals("MV-001", byCode.get(0).getCode());

        List<MovieShow> byGenre = showService.search("Animation");
        assertFalse(byGenre.isEmpty());
        assertTrue(byGenre.stream().allMatch(s -> s.getGenre().toLowerCase().contains("animation")));
    }
}
