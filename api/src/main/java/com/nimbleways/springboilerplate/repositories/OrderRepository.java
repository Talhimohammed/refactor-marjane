package com.nimbleways.springboilerplate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nimbleways.springboilerplate.entities.Order;
import java.util.Optional;
import java.util.UUID;

/**
 * Référentiel d'accès aux données des commandes.
 * Fournit les opérations CRUD sur l'entité {@link Order} via Spring Data JPA.
 */
public interface OrderRepository extends JpaRepository<Order, UUID> {
    /**
     * Recherche une commande par son identifiant numérique.
     *
     * @param orderId l'identifiant de la commande
     * @return un {@link Optional} contenant la commande si elle existe, vide sinon
     */
    Optional<Order> findById(Long orderId);
}
