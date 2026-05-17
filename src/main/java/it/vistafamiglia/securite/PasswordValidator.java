package it.vistafamiglia.securite;

/**
 * Valide la complexité des mots de passe.
 * Règles : min 8 caractères, 1 majuscule, 1 minuscule, 1 chiffre, 1 caractère spécial.
 */
public final class PasswordValidator {

    private static final int MIN_LENGTH = 8;

    private PasswordValidator() {}

    /**
     * Valide le mot de passe et lève une IllegalArgumentException avec un message explicite si invalide.
     */
    public static void validate(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                "Le mot de passe doit contenir au moins " + MIN_LENGTH + " caractères.");
        }
        if (!password.chars().anyMatch(Character::isUpperCase)) {
            throw new IllegalArgumentException(
                "Le mot de passe doit contenir au moins une lettre majuscule.");
        }
        if (!password.chars().anyMatch(Character::isLowerCase)) {
            throw new IllegalArgumentException(
                "Le mot de passe doit contenir au moins une lettre minuscule.");
        }
        if (!password.chars().anyMatch(Character::isDigit)) {
            throw new IllegalArgumentException(
                "Le mot de passe doit contenir au moins un chiffre.");
        }
        if (!password.chars().anyMatch(c -> "!@#$%^&*()_+-=[]{}|;':\",./<>?".indexOf(c) >= 0)) {
            throw new IllegalArgumentException(
                "Le mot de passe doit contenir au moins un caractère spécial (!@#$%^&*...).");
        }
    }
}
