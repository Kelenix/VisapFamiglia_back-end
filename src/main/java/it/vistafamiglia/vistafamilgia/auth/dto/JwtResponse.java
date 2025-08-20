package it.vistafamiglia.vistafamilgia.auth.dto;

/**
 * DTO de réponse pour l'authentification JWT
 *
 * Cette classe encapsule la réponse d'authentification après une connexion réussie
 * ou une inscription. Elle contient le token JWT qui sera utilisé pour :
 * - Authentifier les requêtes suivantes
 * - Accéder aux ressources protégées
 * - Maintenir la session utilisateur
 *
 * Utilise un record Java pour une implémentation immuable et concise.
 *
 * @param token Le token JWT généré pour l'utilisateur authentifié
 */
public record JwtResponse(String token) {
}
