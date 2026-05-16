package it.vistafamiglia;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("Admin@2026");
        System.out.println("=== HASH ===");
        System.out.println(hash);
        System.out.println("=== VERIFY ===");
        System.out.println(encoder.matches("Admin@2026", hash));
    }
}
