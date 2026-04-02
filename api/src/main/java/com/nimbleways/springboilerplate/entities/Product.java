package com.nimbleways.springboilerplate.entities;

import lombok.*;

import java.time.LocalDate;

import javax.persistence.*;

/**
 * Entité représentante un produit dans l'inventaire Merjane.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class Product {
    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** Lead time */
    @Column(name = "lead_time")
    private Integer leadTime;

    /** Nombre d'unités actuellement disponibles en stock. Décrémenté à chaque commande traitée. */
    @Column(name = "available")
    private Integer available;

    /**
     * Type du produit. Détermine les règles métier appliquées lors du traitement d'une commande.
     * Valeurs possibles : {@code "NORMAL"}, {@code "SEASONAL"}, {@code "EXPIRABLE"}.
     */
    @Column(name = "type")
    private String type;

    /** Nom du produit, utilisé pour l'identification et les notifications aux clients. */
    @Column(name = "name")
    private String name;

    /**
     * Date d'expiration du produit. Applicable uniquement aux produits de type {@code "EXPIRABLE"}.
     * Au-delà de cette date, le produit ne peut plus être vendu.
     */
    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    /**
     * Date de début de la saison de disponibilité. Applicable uniquement aux produits de type {@code "SEASONAL"}.
     * Avant cette date, le produit est considéré comme non disponible.
     */
    @Column(name = "season_start_date")
    private LocalDate seasonStartDate;

    /**
     * Date de fin de la saison de disponibilité. Applicable uniquement aux produits de type {@code "SEASONAL"}.
     * Si le délai de réapprovisionnement dépasse cette date, le produit est considéré comme indisponible.
     */
    @Column(name = "season_end_date")
    private LocalDate seasonEndDate;
}
