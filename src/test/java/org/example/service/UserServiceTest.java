package org.example.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class UserServiceTest {

    @TempDir static Path tempDir;

    private UserService userService;

    @BeforeEach
    void setUp() {
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        userService = new UserService();
    }

    @AfterEach
    void tearDown() {
        File file = new File("data.json");
        if (file.exists() && !file.delete()) {
            System.err.println("Не удалось удалить data.json");
        }
    }

    @Test
    void testRegisterNewUser() {
        boolean result = userService.register("alice", "pass123");
        assertTrue(result);
        assertNotNull(userService.findUserByLogin("alice"));
    }

    @Test
    void testRegisterDuplicateFails() {
        assertTrue(userService.register("bob", "pass"));
        assertFalse(userService.register("bob", "other"));
    }

    @Test
    void testLoginSuccess() {
        userService.register("charlie", "secret");
        assertTrue(userService.login("charlie", "secret"));
        assertNotNull(userService.getCurrentUser());
    }

    @Test
    void testLoginWrongPassword() {
        userService.register("dave", "123");
        assertFalse(userService.login("dave", "wrong"));
    }

    @Test
    void testLoginNonExistentUser() {
        assertFalse(userService.login("ghost", "any"));
    }
}
