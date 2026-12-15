package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập hợp lệ với username có khoảng trắng và chữ hoa")
    void testLoginValidTrimCaseInsensitive() {
        User user = authService.login("  ADMIN  ", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void testLoginLockedAccount() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "admin, WrongPass1",
            "'', Admin123",
            "'   ', Admin123",
            "unknownUser, Admin123"
    })
    @DisplayName("TC_JU_03: Đăng nhập sai mật khẩu hoặc rỗng trả về null")
    void testLoginInvalidCredentials(String username, String password) {
        assertNull(authService.login(username, password));
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("admin", null));
    }

    @Test
    @DisplayName("TC_JU_04: Đăng ký tài khoản hợp lệ tạo User mới với role USER và active=true")
    void testRegisterValidUser() {
        User created = authService.register("  newuser_01 ", "NewUser01@example.com", "Pass123", "Pass123");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("newuser_01", created.getUsername());
        assertEquals("NewUser01@example.com", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "abcdef", "123456", "pass 123"})
    @DisplayName("TC_JU_05a: Đăng ký với mật khẩu không hợp lệ ném IllegalArgumentException")
    void testRegisterInvalidPassword(String badPassword) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("validuser", "valid@example.com", badPassword, badPassword)
        );
    }

    @Test
    @DisplayName("TC_JU_05b: Đăng ký trùng username/email hoặc confirmPassword lệch ném IllegalArgumentException")
    void testRegisterDuplicateAndMismatchConfirm() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ADMIN", "unique@example.com", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("uniqueuser", "admin@cinema.local", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("uniqueuser", "unique@example.com", "Pass123", "Pass124"));
    }
}
