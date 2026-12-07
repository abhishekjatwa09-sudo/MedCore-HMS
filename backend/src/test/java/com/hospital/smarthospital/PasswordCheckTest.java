package com.hospital.smarthospital;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordCheckTest {

    @Test
    void checkAdminPassword() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String storedHash = "$2a$10$1E4znZ1W.q3a.mZQYd5zxOeka6.6LdpwGzZCaAkuw7KyvVA9vubey";

        boolean matches = encoder.matches("admin123", storedHash);

        System.out.println("ADMIN PASSWORD MATCH: " + matches);

        assertTrue(matches, "Admin password does not match!");
    }
}