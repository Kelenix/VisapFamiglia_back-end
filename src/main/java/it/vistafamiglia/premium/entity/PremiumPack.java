package it.vistafamiglia.premium.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Pack premium VisApp — geree par l'admin.
 * Affiche sur la page publique /visa-premium.
 */
@Entity
@Table(name = "premium_packs", indexes = {
    @Index(name = "idx_pack_sort", columnList = "sort_order"),
    @Index(name = "idx_pack_active", columnList = "active")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PremiumPack {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /** Nom du pack (ex: "VISAPP PREMIUM (LIGHT)"). */
    @Column(nullable = false, length = 200)
    private String name;

    /** Prix en unite monetaire (ex: 50000). */
    @Column(nullable = false)
    private Long price;

    /** Devise (ex: "FCFA"). */
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String currency = "FCFA";

    /** Label du tier affiche sous le prix (ex: "Light", "Gold"). */
    @Column(name = "tier_label", nullable = false, length = 50)
    private String tierLabel;

    /** Liste des fonctionnalites, une par ligne (separees par \n). */
    @Column(nullable = false, length = 2000)
    private String features;

    /** Pack recommande (badge vert). */
    @Column(nullable = false)
    @Builder.Default
    private Boolean recommended = false;

    /** Ordre d'affichage (1 = premier). */
    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    /** Pack actif (visible sur la page publique). */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /** URL du bouton Souscrire (lien externe ou WhatsApp). */
    @Column(name = "subscribe_url", length = 500)
    private String subscribeUrl;

    /** Info de paiement affichee sous le bouton. */
    @Column(name = "payment_info", length = 300)
    @Builder.Default
    private String paymentInfo = "Ou Orange Money au 690 082 792 - Yonkeu L. Fabrice";

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;
}
