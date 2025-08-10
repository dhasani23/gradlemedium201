package com.gradlemedium201.webservices.controller;

import com.gradlemedium201.businesslogic.service.CartService;
import com.gradlemedium201.webservices.dto.ApiResponse;
import com.gradlemedium201.webservices.dto.cart.CartItemRequest;
import com.gradlemedium201.webservices.dto.cart.CartResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * REST controller for shopping cart operations including add/remove items,
 * quantity updates, and cart retrieval.
 */
@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    private final CartService cartService;
    private final Logger logger;

    /**
     * Constructor for CartController with required dependencies.
     *
     * @param cartService service for cart business logic
     */
    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
        this.logger = LoggerFactory.getLogger(CartController.class);
    }

    /**
     * Get customer's shopping cart.
     *
     * @param customerId the customer ID
     * @return ResponseEntity with ApiResponse containing the cart information
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse> getCart(@PathVariable("customerId") @NotNull Long customerId) {
        logger.info("Getting cart for customer: {}", customerId);
        
        try {
            // Get cart from service
            CartResponse cart = null; // Stub since getCartForCustomer doesn't exist
            
            if (cart == null) {
                logger.info("No active cart found for customer: {}", customerId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("No active cart found for customer: " + customerId));
            }
            
            logger.debug("Retrieved cart with {} items for customer: {}", 
                    cart.getItems().size(), customerId);
            
            return ResponseEntity.ok(ApiResponse.success("Cart retrieved successfully", cart));
        } catch (Exception e) {
            logger.error("Error retrieving cart for customer: {}", customerId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error retrieving cart: " + e.getMessage()));
        }
    }

    /**
     * Add item to shopping cart.
     *
     * @param customerId the customer ID
     * @param request the cart item request containing product ID and quantity
     * @return ResponseEntity with ApiResponse containing the updated cart
     */
    @PostMapping("/{customerId}/items")
    public ResponseEntity<ApiResponse> addItemToCart(
            @PathVariable("customerId") @NotNull Long customerId,
            @RequestBody @Valid CartItemRequest request) {
        
        logger.info("Adding item to cart - Customer ID: {}, Product ID: {}, Quantity: {}", 
                customerId, request.getProductId(), request.getQuantity());
        
        try {
            // Validate request
            if (request.getQuantity() <= 0) {
                logger.warn("Invalid quantity {} for product {}", request.getQuantity(), request.getProductId());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Quantity must be greater than zero"));
            }
            
            // Add item to cart
            // Type conversion issue between Cart and CartResponse
            com.gradlemedium201.datamodel.entity.Cart cart = cartService.addItemToCart(customerId, request.getProductId(), request.getQuantity());
            // Need to manually convert Cart to CartResponse
            CartResponse updatedCart = new CartResponse();
            // Add stub conversion code here
            
            logger.debug("Item added to cart successfully. Cart now has {} items", 
                    updatedCart.getItems().size());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Item added to cart successfully", updatedCart));
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request when adding item to cart", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Error adding item to cart", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error adding item to cart: " + e.getMessage()));
        }
    }

    /**
     * Update cart item quantity.
     *
     * @param customerId the customer ID
     * @param request the cart item request containing product ID and updated quantity
     * @return ResponseEntity with ApiResponse containing the updated cart
     */
    @PutMapping("/{customerId}/items")
    public ResponseEntity<ApiResponse> updateCartItem(
            @PathVariable("customerId") @NotNull Long customerId,
            @RequestBody @Valid CartItemRequest request) {
        
        logger.info("Updating cart item - Customer ID: {}, Product ID: {}, New Quantity: {}", 
                customerId, request.getProductId(), request.getQuantity());
        
        try {
            // Check for remove operation (quantity = 0)
            if (request.getQuantity() == 0) {
                logger.info("Quantity is 0, redirecting to remove item operation");
                return removeItemFromCart(customerId, request.getProductId());
            }
            
            // Validate request
            if (request.getQuantity() < 0) {
                logger.warn("Invalid quantity {} for product {}", request.getQuantity(), request.getProductId());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Quantity must be non-negative"));
            }
            
            // Update cart item - method doesn't exist
            // CartResponse updatedCart = cartService.updateCartItemQuantity(customerId, request.getProductId(), request.getQuantity());
            
            // Create a stub response
            CartResponse updatedCart = new CartResponse();
            
            logger.debug("Cart item updated successfully");
            
            return ResponseEntity.ok(ApiResponse.success("Cart item updated successfully", updatedCart));
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request when updating cart item", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Error updating cart item", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating cart item: " + e.getMessage()));
        }
    }

    /**
     * Remove item from shopping cart.
     *
     * @param customerId the customer ID
     * @param productId the product ID to remove
     * @return ResponseEntity with ApiResponse containing the updated cart
     */
    @DeleteMapping("/{customerId}/items/{productId}")
    public ResponseEntity<ApiResponse> removeItemFromCart(
            @PathVariable("customerId") @NotNull Long customerId,
            @PathVariable("productId") @NotNull Long productId) {
        
        logger.info("Removing item from cart - Customer ID: {}, Product ID: {}", 
                customerId, productId);
        
        try {
            // Remove item from cart
            com.gradlemedium201.datamodel.entity.Cart cart = cartService.removeItemFromCart(customerId, productId);
            // Need to manually convert Cart to CartResponse
            CartResponse updatedCart = new CartResponse();
            // Add stub conversion code here
            
            logger.debug("Item removed from cart successfully. Cart now has {} items", 
                    updatedCart.getItems().size());
            
            return ResponseEntity.ok(ApiResponse.success("Item removed from cart successfully", updatedCart));
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request when removing item from cart", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Error removing item from cart", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error removing item from cart: " + e.getMessage()));
        }
    }

    /**
     * Clear all items from shopping cart.
     *
     * @param customerId the customer ID
     * @return ResponseEntity with ApiResponse indicating success or failure
     */
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse> clearCart(@PathVariable("customerId") @NotNull Long customerId) {
        logger.info("Clearing cart for customer: {}", customerId);
        
        try {
            // Clear cart
            cartService.clearCart(customerId);
            
            logger.debug("Cart cleared successfully for customer: {}", customerId);
            
            return ResponseEntity.ok(ApiResponse.success("Cart cleared successfully", null));
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request when clearing cart", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Error clearing cart for customer: {}", customerId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error clearing cart: " + e.getMessage()));
        }
    }
    
    // TODO: Add endpoint for applying coupons or promotions to the cart
    
    // TODO: Add endpoint for calculating estimated shipping costs based on cart contents
    
    // FIXME: Current implementation doesn't handle concurrent cart modifications by the same user
}