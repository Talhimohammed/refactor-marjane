package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@UnitTest
class ProductServiceTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;



    @Test
    void handleNormalProduct_whenAvailable_shouldDecrementStock() {
        // GIVEN
        Product product = new Product(null, 15, 10, "NORMAL", "USB Cable", null, null, null);

        // WHEN
        productService.handleNormalProduct(product);

        // THEN
        assertEquals(9, product.getAvailable());
        verifyNoInteractions(notificationService);
    }

    @Test
    void handleNormalProduct_whenNotAvailableAndLeadTimePositive_shouldNotifyDelay() {
        // GIVEN
        Product product = new Product(null, 15, 0, "NORMAL", "USB Cable", null, null, null);

        // WHEN
        productService.handleNormalProduct(product);

        // THEN
        assertEquals(0, product.getAvailable());
        assertEquals(15, product.getLeadTime());
        verify(notificationService, times(1)).sendDelayNotification(15, "USB Cable");
    }

    @Test
    void handleNormalProduct_whenNotAvailableAndLeadTimeZero_shouldDoNothing() {
        // GIVEN
        Product product = new Product(null, 0, 0, "NORMAL", "USB Cable", null, null, null);

        // WHEN
        productService.handleNormalProduct(product);

        // THEN
        assertEquals(0, product.getAvailable());
        verifyNoInteractions(notificationService);
    }

    // ==================== notifyDelay ====================

    @Test
    void notifyDelay_shouldUpdateLeadTimeAndSendNotification() {
        // GIVEN
        Product product = new Product(null, 5, 0, "NORMAL", "RJ45 Cable", null, null, null);

        // WHEN
        productService.notifyDelay(20, product);

        // THEN
        assertEquals(20, product.getLeadTime());
        verify(notificationService, times(1)).sendDelayNotification(20, "RJ45 Cable");
    }

    // ==================== handleSeasonalProduct ====================

    @Test
    void handleSeasonalProduct_whenInSeasonAndAvailable_shouldDecrementStock() {
        // GIVEN
        Product product = new Product(null, 15, 10, "SEASONAL", "Watermelon",
                null, LocalDate.now().minusDays(10), LocalDate.now().plusDays(30));

        // WHEN
        productService.handleSeasonalProduct(product);

        // THEN
        assertEquals(9, product.getAvailable());
        verifyNoInteractions(notificationService);
    }

    @Test
    void handleSeasonalProduct_whenSeasonNotStartedYet_shouldNotifyOutOfStockAndSetAvailableToZero() {
        // GIVEN
        Product product = new Product(null, 15, 10, "SEASONAL", "Grapes",
                null, LocalDate.now().plusDays(30), LocalDate.now().plusDays(90));

        // WHEN
        productService.handleSeasonalProduct(product);

        // THEN
        assertEquals(0, product.getAvailable());
        verify(notificationService, times(1)).sendOutOfStockNotification("Grapes");
    }

    @Test
    void handleSeasonalProduct_whenInSeasonAndNotAvailableAndLeadTimeWithinSeason_shouldNotifyDelay() {
        // GIVEN
        Product product = new Product(null, 5, 0, "SEASONAL", "Watermelon",
                null, LocalDate.now().minusDays(10), LocalDate.now().plusDays(30));

        // WHEN
        productService.handleSeasonalProduct(product);

        // THEN
        assertEquals(5, product.getLeadTime());
        verify(notificationService, times(1)).sendDelayNotification(5, "Watermelon");
    }

    // ==================== handleExpiredProduct ====================

    @Test
    void handleExpiredProduct_whenAvailableAndNotExpired_shouldDecrementStock() {
        // GIVEN
        Product product = new Product(null, 15, 10, "EXPIRABLE", "Butter",
                LocalDate.now().plusDays(20), null, null);

        // WHEN
        productService.handleExpiredProduct(product);

        // THEN
        assertEquals(9, product.getAvailable());
        verifyNoInteractions(notificationService);
    }

    @Test
    void handleExpiredProduct_whenExpired_shouldNotifyExpirationAndSetAvailableToZero() {
        // GIVEN
        LocalDate expiryDate = LocalDate.now().minusDays(2);
        Product product = new Product(null, 15, 5, "EXPIRABLE", "Milk",
                expiryDate, null, null);

        // WHEN
        productService.handleExpiredProduct(product);

        // THEN
        assertEquals(0, product.getAvailable());
        verify(notificationService, times(1)).sendExpirationNotification("Milk", expiryDate);
    }

    @Test
    void handleExpiredProduct_whenNotAvailableAndNotExpired_shouldNotifyExpirationAndSetAvailableToZero() {
        // GIVEN
        LocalDate expiryDate = LocalDate.now().plusDays(10);
        Product product = new Product(null, 15, 0, "EXPIRABLE", "Butter",
                expiryDate, null, null);

        // WHEN
        productService.handleExpiredProduct(product);

        // THEN
        assertEquals(0, product.getAvailable());
        verify(notificationService, times(1)).sendExpirationNotification("Butter", expiryDate);
    }

    // ==================== saveAll ====================

    @Test
    void saveAll_shouldDelegateToRepository() {
        // GIVEN
        Product p1 = new Product(null, 15, 10, "NORMAL", "USB Cable", null, null, null);
        Product p2 = new Product(null, 10, 5, "NORMAL", "HDMI Cable", null, null, null);
        Set<Product> products = Set.of(p1, p2);

        // WHEN
        productService.saveAll(products);

        // THEN
        verify(productRepository, times(1)).saveAll(products);
    }
}

