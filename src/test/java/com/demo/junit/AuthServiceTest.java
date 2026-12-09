package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - AuthService Unit Tests")
public class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Dang nhap thanh cong voi tai khoan active")
    void testLoginSuccess() {
        User user = authService.login("admin", "Admin@123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Dang nhap that bai khi tai khoan bi khoa")
    void testLoginLockedAccount() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("lockeduser", "Lock@123"));
        assertTrue(ex.getMessage().toLowerCase().contains("khoa"));
    }

    @Test
    @DisplayName("TC_JU_03: Dang nhap that bai khi sai mat khau")
    void testLoginWrongPassword() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.login("admin", "Wrong@123"));
        assertTrue(ex.getMessage().toLowerCase().contains("mat khau"));
    }

    @Test
    @DisplayName("TC_JU_04: Dang ky tai khoan moi hop le")
    void testRegisterSuccess() {
        User created = authService.register("newuser_01", "new01@fpt.edu.vn", "Pass@123", "Pass@123");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("newuser_01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ab123", "abcdef12", "ABCDEFGH"})
    @DisplayName("TC_JU_05: Dang ky that bai khi mat khau khong dat chuan")
    void testRegisterInvalidPassword(String invalidPassword) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_user", "valid@fpt.edu.vn", invalidPassword, invalidPassword));
    }
}
