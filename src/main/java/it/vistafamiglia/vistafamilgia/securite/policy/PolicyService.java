package it.vistafamiglia.vistafamilgia.securite.policy;

import it.vistafamiglia.vistafamilgia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.vistafamilgia.parent.entity.VerificationStatus;
import it.vistafamiglia.vistafamilgia.parent.repository.ParentLinkRepository;
import it.vistafamiglia.vistafamilgia.user.entity.RoleName;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service centralisant les règles d'accès (policies) utilisées par les annotations @PreAuthorize.
 *
 * <p>Ce service expose des méthodes booléennes consommables depuis SpEL, par exemple:
 * {@code @PreAuthorize("@policyService.canVerifyDocuments(authentication)")}.
 *
 * <p>Il regroupe des vérifications de type ABAC (Attribute-Based Access Control)
 * combinant attributs utilisateur (rôles) et attributs métier (propriétaire du dossier, etc.).
 *
 * <p>Important: Ne pas y mettre de logique lourde; ces méthodes doivent rester rapides,
 * déterministes et sans effets de bord.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PolicyService {

	private final VisaDossierRepository dossierRepository;
	private final ParentLinkRepository parentLinkRepository;


	/**
	 * Vérifie si l'utilisateur courant est propriétaire du dossier donné OU possède un rôle privilégié.
	 *
	 * <ul>
	 *   <li>Autorise si l'utilisateur a le rôle ROLE_ADMIN ou ROLE_AGENT</li>
	 *   <li>Autorise si l'utilisateur est le propriétaire du dossier</li>
	 *   <li>Refuse sinon</li>
	 * </ul>
	 *
	 * @param authentication authentification courante (injetée par Spring Security)
	 * @param dossierId identifiant du dossier ciblé
	 * @return true si autorisé, false sinon
	 */
	public boolean isOwnerOrAgent(Authentication authentication, UUID dossierId) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		// L’administrateur et l’agent peuvent accéder à tous les dossiers
		if (user.getRoles().contains(RoleName.ROLE_ADMIN) ||
				user.getRoles().contains(RoleName.ROLE_AGENT)) {
			return true;
		}

		// Vérifier si l’utilisateur est le propriétaire du dossier
		return dossierRepository.findById(dossierId)
				.map(dossier -> dossier.getOwner().getId().equals(user.getId()))
				.orElse(false);
	}

	/**
	 * Vérifie si l'utilisateur peut accéder à un dossier (propriétaire, parent/agent ou rôle privilégié).
	 *
	 * <p>Actuellement, la règle est équivalente à {@link #isOwnerOrAgent(Authentication, UUID)}
	 * sans la logique parent, conservée ici pour extension future.</p>
	 *
	 * @param authentication authentification courante
	 * @param dossierId identifiant du dossier
	 * @return true si autorisé, false sinon
	 */
	public boolean canAccessDossier(Authentication authentication, UUID dossierId) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		// L’administrateur et l’agent peuvent accéder à tous les dossiers
		if (user.getRoles().contains(RoleName.ROLE_ADMIN) ||
				user.getRoles().contains(RoleName.ROLE_AGENT)) {
			return true;
		}

		// Vérifier si l’utilisateur est le propriétaire du dossier
		if (dossierRepository.findById(dossierId)
				.map(dossier -> dossier.getOwner().getId().equals(user.getId()))
				.orElse(false)) {
			return true;
		}

		// Vérifier si l’utilisateur est le parent du propriétaire du dossier
		if (user.getRoles().contains(RoleName.ROLE_PARENT)) {
			return dossierRepository.findById(dossierId)
					.map(dossier -> {
						User child = dossier.getOwner();
						return parentLinkRepository.existsByParentAndChildAndStatus(user, child,
								VerificationStatus.VERIFIED);
					})
					.orElse(false);
		}
		return false;
	}

	/**
	 * Vérifie si l'utilisateur peut téléverser (uploader) des documents.
	 *
	 * <ul>
	 *   <li>ROLE_ETUDIANT: autorisé (ses propres documents)</li>
	 *   <li>ROLE_AGENT: autorisé</li>
	 *   <li>ROLE_ADMIN: autorisé</li>
	 * </ul>
	 *
	 * @param authentication authentification courante
	 * @return true si autorisé, false sinon
	 */
	public boolean canUploadDocuments(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		// Les étudiants peuvent télécharger leurs propres documents
		if (user.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
			return true;
		}

		// Les agents peuvent télécharger des documents à des fins de vérification
		if (user.getRoles().contains(RoleName.ROLE_AGENT)) {
			return true;
		}

		// L’administrateur peut télécharger des documents
		if (user.getRoles().contains(RoleName.ROLE_ADMIN)) {
			return true;
		}
		return false;
	}

	/**
	 * Vérifie si l'utilisateur peut vérifier les documents (workflow de validation).
	 *
	 * <p>Règle: seuls ROLE_AGENT et ROLE_ADMIN sont autorisés.</p>
	 *
	 * <p>Utilisation typique:
	 * {@code @PreAuthorize("@policyService.canVerifyDocuments(authentication)")}.</p>
	 *
	 * @param authentication authentification courante
	 * @return true si l'utilisateur a le rôle adéquat, sinon false
	 */
	public boolean canVerifyDocuments(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		// Seuls les agents et les administrateurs peuvent vérifier les documents
		return user.getRoles().contains(RoleName.ROLE_AGENT) ||
				user.getRoles().contains(RoleName.ROLE_ADMIN);
	}

	/**
	 * Vérifier si l’utilisateur peut gérer les liens parents
	 */
	public boolean canManageParentLinks(Authentication authentication, UUID parentLinkId) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		// L’administrateur et l’agent peuvent gérer tous les liens parentaux
		if (user.getRoles().contains(RoleName.ROLE_ADMIN) ||
				user.getRoles().contains(RoleName.ROLE_AGENT)) {
			return true;
		}

		// Les parents peuvent gérer leurs propres liens
		if (user.getRoles().contains(RoleName.ROLE_PARENT)) {
			return parentLinkRepository.findById(parentLinkId)
					.map(link -> link.getParent().getId().equals(user.getId()))
					.orElse(false);
		}

		return false;
	}

	/**
	 * Indique si l'utilisateur est mineur (< 18 ans).
	 *
	 * <p>Place-holder: dépendra de la date de naissance du profil étudiant.
	 * Retourne actuellement false par défaut.</p>
	 *
	 * @param authentication authentification courante
	 * @return true si mineur, sinon false (implémentation future)
	 */
	public boolean isMinor(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		// Vérifier si l’utilisateur a le rôle d’étudiant
		if (!user.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
			return false;
		}

		// Cela devrait être mis en œuvre en fonction de la date de naissance du profil de l’étudiant
		// Pour l’instant, on renvoie false en tant qu’espace réservé
		return false;
	}

	/**
	 * Vérifie si l'utilisateur peut accéder aux fonctionnalités réservées aux mineurs.
	 *
	 * <ul>
	 *   <li>ROLE_ADMIN / ROLE_AGENT: toujours autorisés</li>
	 *   <li>Sinon: autorisé si l'utilisateur est mineur (implémentation future)</li>
	 * </ul>
	 *
	 * @param authentication authentification courante
	 * @return true si autorisé, false sinon
	 */
	public boolean canAccessMinorFeatures(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		// L’administrateur et l’agent peuvent accéder aux fonctionnalités mineures
		if (user.getRoles().contains(RoleName.ROLE_ADMIN) ||
				user.getRoles().contains(RoleName.ROLE_AGENT)) {
			return true;
		}

		// Vérifiez si l’utilisateur est mineur
		return isMinor(authentication);
	}

	/**
	 * Vérifie si l'utilisateur peut poursuivre un flux sans assistance d'un agent.
	 *
	 * <ul>
	 *   <li>ROLE_ADMIN / ROLE_AGENT: toujours autorisés</li>
	 *   <li>Sinon: autorisé si l'utilisateur n'est pas mineur</li>
	 * </ul>
	 *
	 * @param authentication authentification courante
	 * @return true si autorisé, false sinon
	 */
	public boolean canProceedWithoutAssistance(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		User user = (User) authentication.getPrincipal();

		//L’administrateur et l’agent peuvent toujours continuer
		if (user.getRoles().contains(RoleName.ROLE_ADMIN) ||
				user.getRoles().contains(RoleName.ROLE_AGENT)) {
			return true;
		}

		// Vérifiez si l’utilisateur est mineur
		return !isMinor(authentication);
	}
}
