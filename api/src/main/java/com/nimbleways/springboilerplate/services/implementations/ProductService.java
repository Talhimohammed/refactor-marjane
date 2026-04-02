package com.nimbleways.springboilerplate.services.implementations;
import java.time.LocalDate;
import java.util.Collection;

import org.springframework.stereotype.Service;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

/**
 * Service métier responsable de la gestion des produits dans l'inventaire Merjane.
 */
@Service
public class ProductService {

    /** DAO des produits pour les opérations de persistance. */
    ProductRepository productRepository;

    /** Service de notification utilisé pour informer les clients des délais, ruptures de stock et expirations. */
    NotificationService notificationService;

    public ProductService(ProductRepository productRepository, NotificationService notificationService) {
        this.productRepository = productRepository;
        this.notificationService = notificationService;
    }

    /**
     * Gère le traitement d'un produit normal lors d'une commande.
     * @param p le produit normal à traiter
     */
    public void handleNormalProduct(Product p) {
        if (p.getAvailable() > 0) {
            p.setAvailable(p.getAvailable() - 1);
        } else {
            int leadTime = p.getLeadTime();
            if (leadTime > 0) {
                notifyDelay(leadTime, p);
            }
        }
    }

    /**
     * Notifie le client d'un délai de réapprovisionnement pour un produit en rupture de stock.
     * Met à jour le leadTime du produit en base et envoie une notification de délai.
     *
     * @param leadTime le délai de réapprovisionnement en jours
     * @param p        le produit concerné
     */
    public void notifyDelay(int leadTime, Product p) {
        p.setLeadTime(leadTime);
        notificationService.sendDelayNotification(leadTime, p.getName());
    }


    public void handleSeasonalProduct(Product p) {
        LocalDate now = LocalDate.now();
        if (now.isAfter(p.getSeasonStartDate()) && now.isBefore(p.getSeasonEndDate()) && p.getAvailable() > 0) {
            p.setAvailable(p.getAvailable() - 1);
        } else if (now.plusDays(p.getLeadTime()).isAfter(p.getSeasonEndDate())) {
            handleOutOfStock(p);
        } else if (p.getSeasonStartDate().isAfter(now)) {
            handleOutOfStock(p);
        } else {
            notifyDelay(p.getLeadTime(), p);
        }
    }

    /**
     * Gère un produit en rupture de stock : envoie une notification d'indisponibilité,
     * met le stock à 0 et sauvegardeE le produit.
     *
     * @param p le produit en rupture de stock
     */
    private void handleOutOfStock(Product p) {
        notificationService.sendOutOfStockNotification(p.getName());
        p.setAvailable(0);
    }

    /**
     * Gère le traitement d'un produit périssable lors d'une command.
     * <ul>
     *     <li>Si disponible et non expiré : décrémente le stock.</li>
     *     <li>Si expiré ou en rupture : notification d'expiration et stock mis à 0.</li>
     * </ul>
     *
     * @param p le produit périssable à traiter
     */
    public void handleExpiredProduct(Product p) {
        if (p.getAvailable() > 0 && p.getExpiryDate().isAfter(LocalDate.now())) {
            p.setAvailable(p.getAvailable() - 1);
        } else {
            notificationService.sendExpirationNotification(p.getName(), p.getExpiryDate());
            p.setAvailable(0);
        }
    }


    /**
     * Sauvegarde une collection de produits en une seule opération batch.
     *
     * @param products les produits à persister
     */
    public void saveAll(Collection<Product> products) {
        productRepository.saveAll(products);
    }

}
