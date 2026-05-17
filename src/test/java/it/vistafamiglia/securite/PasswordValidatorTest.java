package it.vistafamiglia.securite;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTest {

    @Test
    void validPassword_passes() {
        assertDoesNotThrow(() -> PasswordValidator.validate("Secure@1234"));
    }

    @Test
    void tooShort_fails() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> PasswordValidator.validate("Ab@1"));
        assertTrue(ex.getMessage().contains("8"));
    }

    @Test
    void noUppercase_fails() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> PasswordValidator.validate("secure@1234"));
        assertTrue(ex.getMessage().toLowerCase().contains("majuscule"));
    }

    @Test
    void noLowercase_fails() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> PasswordValidator.validate("SECURE@1234"));
        assertTrue(ex.getMessage().toLowerCase().contains("minuscule"));
    }

    @Test
    void noDigit_fails() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> PasswordValidator.validate("Secure@abcd"));
        assertTrue(ex.getMessage().toLowerCase().contains("chiffre"));
    }

    @Test
    void noSpecialChar_fails() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> PasswordValidator.validate("Secure1234"));
        assertTrue(ex.getMessage().toLowerCase().contains("spécial"));
    }

    @Test
    void nullPassword_fails() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordValidator.validate(null));
    }
}
