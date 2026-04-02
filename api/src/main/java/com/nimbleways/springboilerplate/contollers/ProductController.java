package com.nimbleways.springboilerplate.contollers;

import com.nimbleways.springboilerplate.dto.product.ProcessOrderResponse;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.services.implementations.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST responsable du traitement des commandes.
 */
@RestController
@RequestMapping("/orders")
public class ProductController {

    /**
     * Service métier de gestion des commandes, injecté via le constructeur.
     */
    private final OrderService orderService;

    /**
     * Constructor
     *
     * @param orderService le service métier de gestion des commandes
     */
    public ProductController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Traite une commande identifiée par son ID.
     *
     * @param orderId l'identifiant de la commande à traiter
     * @return un {@link ProcessOrderResponse} contenant l'ID de la commande traitée
     */
    @PostMapping("{orderId}/processOrder")
    @ResponseStatus(HttpStatus.OK)
    public ProcessOrderResponse processOrder(@PathVariable Long orderId) {
        Order order = orderService.processOrder(orderId);
        return new ProcessOrderResponse(order.getId());
    }
}
