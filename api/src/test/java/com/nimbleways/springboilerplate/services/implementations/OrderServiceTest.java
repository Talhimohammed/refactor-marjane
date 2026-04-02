package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@UnitTest
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private OrderService orderService;


    @Test
    void processOrder_whenOrderNotFound_shouldThrowIllegalArgumentException() {
        // GIVEN
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // WHEN / THEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.processOrder(999L)
        );
        assertEquals("Order not found with id: 999", exception.getMessage());
        verifyNoInteractions(productService);
    }



    @Test
    void processOrder_withNormalProduct_shouldDelegateToHandleNormalProduct() {
        // GIVEN
        Product normalProduct = new Product(1L, 15, 10, "NORMAL", "USB Cable", null, null, null);
        Set<Product> products = Set.of(normalProduct);
        Order order = new Order(1L, products);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        // WHEN
        Order result = orderService.processOrder(1L);

        // THEN
        assertEquals(1L, result.getId());
        verify(productService, times(1)).handleNormalProduct(normalProduct);
        verify(productService, times(1)).saveAll(products);
    }


    @Test
    void processOrder_withSeasonalProduct_shouldDelegateToHandleSeasonalProduct() {
        // GIVEN
        Product seasonalProduct = new Product(2L, 15, 10, "SEASONAL", "Watermelon",
                null, LocalDate.now().minusDays(5), LocalDate.now().plusDays(30));
        Set<Product> products = Set.of(seasonalProduct);
        Order order = new Order(2L, products);

        when(orderRepository.findById(2L)).thenReturn(Optional.of(order));

        // WHEN
        Order result = orderService.processOrder(2L);

        // THEN
        assertEquals(2L, result.getId());
        verify(productService, times(1)).handleSeasonalProduct(seasonalProduct);
        verify(productService, times(1)).saveAll(products);
    }


    @Test
    void processOrder_withExpirableProduct_shouldDelegateToHandleExpiredProduct() {
        // GIVEN
        Product expirableProduct = new Product(3L, 15, 10, "EXPIRABLE", "Butter",
                LocalDate.now().plusDays(20), null, null);
        Set<Product> products = Set.of(expirableProduct);
        Order order = new Order(3L, products);

        when(orderRepository.findById(3L)).thenReturn(Optional.of(order));

        // WHEN
        Order result = orderService.processOrder(3L);

        // THEN
        assertEquals(3L, result.getId());
        verify(productService, times(1)).handleExpiredProduct(expirableProduct);
        verify(productService, times(1)).saveAll(products);
    }


    @Test
    void processOrder_withUnknownProductType_shouldThrowIllegalArgumentException() {
        // GIVEN
        Product unknownProduct = new Product(4L, 15, 10, "UNKNOWN", "Mystery Item", null, null, null);
        Set<Product> products = Set.of(unknownProduct);
        Order order = new Order(4L, products);

        when(orderRepository.findById(4L)).thenReturn(Optional.of(order));

        // WHEN / THEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.processOrder(4L)
        );
        assertEquals("Unknown product type: UNKNOWN", exception.getMessage());
        verify(productService, never()).handleNormalProduct(any());
        verify(productService, never()).handleSeasonalProduct(any());
        verify(productService, never()).handleExpiredProduct(any());
    }



    @Test
    void processOrder_withMultipleProducts_shouldDelegateEachToCorrectHandler() {
        // GIVEN
        Product normalProduct = new Product(1L, 15, 10, "NORMAL", "USB Cable", null, null, null);
        Product seasonalProduct = new Product(2L, 15, 10, "SEASONAL", "Watermelon",
                null, LocalDate.now().minusDays(5), LocalDate.now().plusDays(30));
        Product expirableProduct = new Product(3L, 15, 10, "EXPIRABLE", "Butter",
                LocalDate.now().plusDays(20), null, null);

        Set<Product> products = new HashSet<>();
        products.add(normalProduct);
        products.add(seasonalProduct);
        products.add(expirableProduct);

        Order order = new Order(5L, products);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));

        // WHEN
        Order result = orderService.processOrder(5L);

        // THEN
        assertEquals(5L, result.getId());
        verify(productService, times(1)).handleNormalProduct(normalProduct);
        verify(productService, times(1)).handleSeasonalProduct(seasonalProduct);
        verify(productService, times(1)).handleExpiredProduct(expirableProduct);
        verify(productService, times(1)).saveAll(products);
    }



    @Test
    void processOrder_withEmptyOrder_shouldNotDelegateToAnyHandlerButSaveAll() {
        // GIVEN
        Set<Product> products = new HashSet<>();
        Order order = new Order(6L, products);

        when(orderRepository.findById(6L)).thenReturn(Optional.of(order));

        // WHEN
        Order result = orderService.processOrder(6L);

        // THEN
        assertEquals(6L, result.getId());
        verify(productService, never()).handleNormalProduct(any());
        verify(productService, never()).handleSeasonalProduct(any());
        verify(productService, never()).handleExpiredProduct(any());
        verify(productService, times(1)).saveAll(products);
    }
}

