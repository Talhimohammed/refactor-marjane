package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enums.ProductTypeEnum;
import com.nimbleways.springboilerplate.repositories.OrderRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Service métier responsable du traitement des commandes.
 * Orchestre le traitement de chaque produit d'une commande en déléguant
 * la logique spécifique au type de produit au {@link ProductService}.
 */
@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    /**
     * Traite une commande identifiée par son ID.
     * @param orderId l'identifiant de la commande à traiter
     * @return la commande traitée
     * @throws IllegalArgumentException si la commande n'existe pas
     */
    @Transactional
    public Order processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
        logger.info("Processing order: {}", order);

        Set<Product> products = order.getItems();
        for (Product product : products) {
            processProduct(product);
        }
        productService.saveAll(products);
        return order;
    }

    /**
     * Traite un produit en fonction de son type en déléguant au {@link ProductService}.
     *
     * @param product le produit à traiter
     */
    private void processProduct(Product product) {
        ProductTypeEnum type = ProductTypeEnum.fromValue(product.getType());
        switch (type) {
            case NORMAL -> productService.handleNormalProduct(product);
            case SEASONAL -> productService.handleSeasonalProduct(product);
            case EXPIRABLE -> productService.handleExpiredProduct(product);
        }
    }
}
