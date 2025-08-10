package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.businesslogic.repository.CartRepository;
import com.gradlemedium201.businesslogic.calculator.PriceCalculator;
import com.gradlemedium201.datamodel.entity.Cart;
import com.gradlemedium201.datamodel.entity.CartItem;
import com.gradlemedium201.datamodel.entity.Product;
import com.gradlemedium201.datamodel.entity.Customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Service class for shopping cart management including adding/removing items, 
 * cart calculations, and cart persistence.
 */
@Service
public class CartService {
    
    private static final Logger logger = LoggerFactory.getLogger(CartService.class);
    
    private final CartRepository cartRepository;
    private final PriceCalculator priceCalculator;
    private final ProductService productService;
    
    /**
     * Constructor for CartService
     * 
     * @param cartRepository Repository for cart data access operations
     * @param priceCalculator Calculator for cart price calculations
     * @param productService Service for product operations
     */
    @Autowired
    public CartService(CartRepository cartRepository, 
                       PriceCalculator priceCalculator, 
                       ProductService productService) {
        this.cartRepository = cartRepository;
        this.priceCalculator = priceCalculator;
        this.productService = productService;
    }
    
    /**
     * Add an item to the customer's cart.
     * If the item already exists in the cart, the quantity will be updated.
     * 
     * @param customerId ID of the customer
     * @param productId ID of the product to add
     * @param quantity Quantity to add
     * @return The updated cart
     * @throws IllegalArgumentException if product or customer not found or quantity is invalid
     */
    @Transactional
    public Cart addItemToCart(Long customerId, Long productId, int quantity) {
        logger.info("Adding product {} to cart for customer {} with quantity {}", productId, customerId, quantity);
        
        if (quantity <= 0) {
            logger.error("Invalid quantity: {}", quantity);
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        // Find or create the customer's cart
        Cart cart = getOrCreateCart(customerId);
        
        // Get the product
        Optional<Product> productOpt = productService.getProductById(productId);
        if (!productOpt.isPresent()) {
            logger.error("Product not found with ID: {}", productId);
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }
        Product product = productOpt.get();
        
        // Check if product is active
        if (!product.isActive()) {
            logger.error("Cannot add inactive product to cart: {}", productId);
            throw new IllegalArgumentException("Product is not available: " + product.getName());
        }
        
        // Check if the product is already in the cart
        CartItem existingItem = cart.findCartItemByProductId(productId);
        
        if (existingItem != null) {
            // Update the existing item quantity
            int newQuantity = existingItem.getQuantity() + quantity;
            existingItem.setQuantity(newQuantity);
            
            // Ensure the unit price is current
            existingItem.setUnitPrice(product.getPrice());
            existingItem.setSubtotal(existingItem.calculateSubtotal());
            
            logger.debug("Updated existing cart item quantity to {}", newQuantity);
        } else {
            // Create a new cart item
            CartItem newItem = new CartItem(product, quantity);
            cart.addCartItem(newItem);
            
            logger.debug("Added new item to cart");
        }
        
        // Recalculate cart totals
        cart.recalculateTotals();
        
        // Save the updated cart
        Cart savedCart = cartRepository.save(cart);
        logger.info("Cart updated successfully for customer {}", customerId);
        
        return savedCart;
    }
    
    /**
     * Remove an item from the customer's cart
     * 
     * @param customerId ID of the customer
     * @param productId ID of the product to remove
     * @return The updated cart
     * @throws IllegalArgumentException if cart or item not found
     */
    @Transactional
    public Cart removeItemFromCart(Long customerId, Long productId) {
        logger.info("Removing product {} from cart for customer {}", productId, customerId);
        
        // Get the customer's cart
        Optional<Cart> cartOpt = cartRepository.findByCustomerId(customerId);
        if (!cartOpt.isPresent()) {
            logger.error("Cart not found for customer: {}", customerId);
            throw new IllegalArgumentException("Cart not found for customer: " + customerId);
        }
        
        Cart cart = cartOpt.get();
        
        // Find the item in the cart
        CartItem itemToRemove = cart.findCartItemByProductId(productId);
        if (itemToRemove == null) {
            logger.error("Item not found in cart: {}", productId);
            throw new IllegalArgumentException("Item not found in cart: " + productId);
        }
        
        // Remove the item
        cart.removeCartItem(itemToRemove);
        
        // Recalculate cart totals
        cart.recalculateTotals();
        
        // Save the updated cart
        Cart savedCart = cartRepository.save(cart);
        logger.info("Item removed from cart for customer {}", customerId);
        
        return savedCart;
    }
    
    /**
     * Update the quantity of an item in the cart
     * 
     * @param customerId ID of the customer
     * @param productId ID of the product to update
     * @param quantity New quantity to set
     * @return The updated cart
     * @throws IllegalArgumentException if cart or item not found, or quantity is invalid
     */
    @Transactional
    public Cart updateItemQuantity(Long customerId, Long productId, int quantity) {
        logger.info("Updating quantity for product {} to {} in cart for customer {}", 
                productId, quantity, customerId);
        
        if (quantity <= 0) {
            // If quantity is zero or negative, remove the item
            return removeItemFromCart(customerId, productId);
        }
        
        // Get the customer's cart
        Optional<Cart> cartOpt = cartRepository.findByCustomerId(customerId);
        if (!cartOpt.isPresent()) {
            logger.error("Cart not found for customer: {}", customerId);
            throw new IllegalArgumentException("Cart not found for customer: " + customerId);
        }
        
        Cart cart = cartOpt.get();
        
        // Find the item in the cart
        CartItem itemToUpdate = cart.findCartItemByProductId(productId);
        if (itemToUpdate == null) {
            logger.error("Item not found in cart: {}", productId);
            throw new IllegalArgumentException("Item not found in cart: " + productId);
        }
        
        // Update the quantity
        itemToUpdate.setQuantity(quantity);
        
        // Recalculate subtotal for the item
        itemToUpdate.setSubtotal(itemToUpdate.calculateSubtotal());
        
        // Recalculate cart totals
        cart.recalculateTotals();
        
        // Save the updated cart
        Cart savedCart = cartRepository.save(cart);
        logger.info("Item quantity updated in cart for customer {}", customerId);
        
        return savedCart;
    }
    
    /**
     * Calculate the total cart amount for a customer including tax and shipping
     * 
     * @param customerId ID of the customer
     * @return The calculated total amount
     * @throws IllegalArgumentException if cart not found
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateCartTotal(Long customerId) {
        logger.info("Calculating cart total for customer {}", customerId);
        
        // Get the customer's cart
        Optional<Cart> cartOpt = cartRepository.findByCustomerId(customerId);
        if (!cartOpt.isPresent()) {
            logger.error("Cart not found for customer: {}", customerId);
            throw new IllegalArgumentException("Cart not found for customer: " + customerId);
        }
        
        Cart cart = cartOpt.get();
        
        // Use price calculator to determine the total
        BigDecimal total = priceCalculator.calculateCartTotal(cart);
        logger.debug("Calculated cart total: {}", total);
        
        return total;
    }
    
    /**
     * Clear all items from a customer's cart
     * 
     * @param customerId ID of the customer
     */
    @Transactional
    public void clearCart(Long customerId) {
        logger.info("Clearing cart for customer {}", customerId);
        
        // Get the customer's cart
        Optional<Cart> cartOpt = cartRepository.findByCustomerId(customerId);
        if (!cartOpt.isPresent()) {
            logger.debug("No cart found for customer: {}", customerId);
            return; // Nothing to clear
        }
        
        Cart cart = cartOpt.get();
        
        // Clear all items
        cart.clear();
        
        // Save the empty cart
        cartRepository.save(cart);
        logger.info("Cart cleared for customer {}", customerId);
    }
    
    /**
     * Get a customer's cart or create a new one if it doesn't exist
     * 
     * @param customerId ID of the customer
     * @return The customer's cart
     * @throws IllegalArgumentException if customer not found
     */
    @Transactional
    public Cart getOrCreateCart(Long customerId) {
        logger.debug("Getting or creating cart for customer {}", customerId);
        
        // Try to find existing cart
        Optional<Cart> existingCart = cartRepository.findByCustomerId(customerId);
        
        if (existingCart.isPresent()) {
            return existingCart.get();
        }
        
        // Cart doesn't exist, create a new one
        // First, we need to get the Customer entity
        // Normally would use CustomerService, but to avoid circular dependency,
        // we'll create a minimal Customer entity just to satisfy the foreign key
        Customer customer = new Customer();
        customer.setId(customerId);
        
        Cart newCart = new Cart(customer);
        return cartRepository.save(newCart);
    }
    
    /**
     * Get a customer's current cart if it exists
     * 
     * @param customerId ID of the customer
     * @return Optional containing cart if found
     */
    @Transactional(readOnly = true)
    public Optional<Cart> getCart(Long customerId) {
        logger.debug("Getting cart for customer {}", customerId);
        return cartRepository.findByCustomerId(customerId);
    }
    
    /**
     * Convert a cart to an order (used when checking out)
     * 
     * @param customerId ID of the customer
     * @return The cart data that can be converted to an order
     */
    @Transactional(readOnly = true)
    public Cart prepareCartForCheckout(Long customerId) {
        logger.info("Preparing cart for checkout for customer {}", customerId);
        
        Optional<Cart> cartOpt = getCart(customerId);
        if (!cartOpt.isPresent() || cartOpt.get().getCartItems().isEmpty()) {
            logger.error("Cart is empty or not found for customer: {}", customerId);
            throw new IllegalStateException("Cart is empty or not found");
        }
        
        // FIXME: Add validation for item availability and current prices
        
        return cartOpt.get();
    }
    
    // TODO: Add method to merge carts when a guest user logs in
    
    // TODO: Add method to save cart for later and restore saved cart
}