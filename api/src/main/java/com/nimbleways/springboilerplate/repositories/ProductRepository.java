package com.nimbleways.springboilerplate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nimbleways.springboilerplate.entities.Product;
import java.util.Optional;
import java.util.UUID;

/**
 * Référentiel d'accès aux données des produits.
 * Fournit les opérations CRUD sur l'entité {@link Product} via Spring Data JPA,
 * ainsi que des méthodes de recherche personnalisées.
 */
public interface ProductRepository extends JpaRepository<Product, UUID> {
    /**
     * Recherche un produit par son identifiant numérique.
     *
     * @param productId l'identifiant du produit
     * @return un {@link Optional} contenant le produit s'il existe, vide sinon
     */
    Optional<Product> findById(Long productId);

    /**
     * Recherche le premier produit correspondant au nom donné.
     *
     * @param name le nom du produit recherché
     * @return un {@link Optional} contenant le produit s'il existe, vide sinon
     */
    Optional<Product> findFirstByName(String name);

}
