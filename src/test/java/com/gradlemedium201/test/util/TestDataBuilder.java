package com.gradlemedium201.test.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Utility class for building test data objects.
 * This class provides methods to create sample data objects for testing purposes
 * such as users, orders, products, etc.
 */
public class TestDataBuilder {

    // Random number generator for test data
    private final Random random;
    
    // Templates for common test data objects
    private final Map<String, Object> dataTemplates;
    
    /**
     * Constructor initializes random generator and data templates
     */
    public TestDataBuilder() {
        this.random = new Random();
        this.dataTemplates = initializeTemplates();
    }
    
    /**
     * Initializes common templates for test data objects
     * 
     * @return Map of predefined templates
     */
    private Map<String, Object> initializeTemplates() {
        Map<String, Object> templates = new HashMap<>();
        
        // Add common templates for repeated use
        templates.put("defaultUser", createDefaultUser());
        templates.put("defaultProduct", createDefaultProduct());
        templates.put("defaultOrder", createDefaultOrder());
        
        return templates;
    }
    
    /**
     * Creates a default user object for templates
     * 
     * @return Map representing a user
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> createDefaultUser() {
        Map<String, Object> user = new HashMap<>();
        user.put("id", 1L);
        user.put("firstName", "John");
        user.put("lastName", "Doe");
        user.put("email", "john.doe@example.com");
        user.put("phoneNumber", "555-123-4567");
        user.put("address", "123 Main St");
        user.put("city", "Anytown");
        user.put("state", "ST");
        user.put("zipCode", "12345");
        user.put("dateOfBirth", LocalDate.of(1980, 1, 1));
        user.put("active", true);
        user.put("createdDate", LocalDateTime.now());
        user.put("updatedDate", LocalDateTime.now());
        return user;
    }
    
    /**
     * Creates a default product object for templates
     * 
     * @return Map representing a product
     */
    private Map<String, Object> createDefaultProduct() {
        Map<String, Object> product = new HashMap<>();
        product.put("id", 1L);
        product.put("name", "Test Product");
        product.put("description", "This is a test product");
        product.put("price", new BigDecimal("29.99"));
        product.put("sku", "TEST-SKU-001");
        product.put("brand", "Test Brand");
        product.put("weight", new BigDecimal("1.5"));
        product.put("dimensions", "10x10x5");
        product.put("active", true);
        product.put("featured", false);
        return product;
    }
    
    /**
     * Creates a default order object for templates
     * 
     * @return Map representing an order
     */
    private Map<String, Object> createDefaultOrder() {
        Map<String, Object> order = new HashMap<>();
        order.put("id", 1L);
        order.put("orderNumber", "ORD-" + System.currentTimeMillis());
        order.put("orderDate", LocalDateTime.now());
        order.put("status", "NEW");
        order.put("totalAmount", new BigDecimal("59.98"));
        order.put("shippingAddress", "123 Main St, Anytown, ST 12345");
        order.put("shippingCost", new BigDecimal("5.99"));
        order.put("tax", new BigDecimal("4.80"));
        order.put("orderItems", new HashSet<>());
        return order;
    }

    /**
     * Builds a test user object with randomized data
     * 
     * @return Object representing a test user
     */
    public Object buildTestUser() {
        @SuppressWarnings("unchecked")
        Map<String, Object> user = new HashMap<>((Map<String, Object>) dataTemplates.get("defaultUser"));
        
        // Randomize the user data
        user.put("id", random.nextLong());
        user.put("firstName", "User" + random.nextInt(1000));
        user.put("lastName", "Test" + random.nextInt(1000));
        user.put("email", "user" + random.nextInt(10000) + "@example.com");
        user.put("phoneNumber", String.format("555-%03d-%04d", random.nextInt(1000), random.nextInt(10000)));
        user.put("zipCode", String.format("%05d", random.nextInt(100000)));
        
        // FIXME: Date of birth should be validated to ensure it's a reasonable age
        int year = 1950 + random.nextInt(50);
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28); // Simple approach to avoid invalid dates
        user.put("dateOfBirth", LocalDate.of(year, month, day));
        
        return user;
    }
    
    /**
     * Builds a test order object with randomized data
     * 
     * @return Object representing a test order
     */
    @SuppressWarnings("unchecked")
    public Object buildTestOrder() {
        Map<String, Object> order = new HashMap<>((Map<String, Object>) dataTemplates.get("defaultOrder"));
        
        // Generate a unique order number
        order.put("id", random.nextLong());
        order.put("orderNumber", "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        // Random order date within the last 30 days
        LocalDateTime orderDate = LocalDateTime.now().minusDays(random.nextInt(30));
        order.put("orderDate", orderDate);
        
        // Random status
        String[] statuses = {"NEW", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};
        order.put("status", statuses[random.nextInt(statuses.length)]);
        
        // Random amounts
        BigDecimal itemTotal = new BigDecimal(String.format("%.2f", 20 + random.nextDouble() * 200));
        BigDecimal shippingCost = new BigDecimal(String.format("%.2f", 4.99 + random.nextDouble() * 15));
        BigDecimal taxRate = new BigDecimal("0.08"); // 8% tax rate
        BigDecimal tax = itemTotal.multiply(taxRate).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal totalAmount = itemTotal.add(shippingCost).add(tax);
        
        order.put("totalAmount", totalAmount);
        order.put("shippingCost", shippingCost);
        order.put("tax", tax);
        
        // TODO: Implement order items generation for more realistic orders
        Set<Object> orderItems = new HashSet<>();
        // Add 1-5 random items to the order
        int itemCount = 1 + random.nextInt(5);
        for (int i = 0; i < itemCount; i++) {
            // This is a placeholder - in a real implementation, we would create actual OrderItem objects
            orderItems.add(new HashMap<String, Object>());
        }
        order.put("orderItems", orderItems);
        
        // Associate with a random user
        order.put("customer", buildTestUser());
        
        return order;
    }
    
    /**
     * Builds a test product object with randomized data
     * 
     * @return Object representing a test product
     */
    @SuppressWarnings("unchecked")
    public Object buildTestProduct() {
        Map<String, Object> product = new HashMap<>((Map<String, Object>) dataTemplates.get("defaultProduct"));
        
        // Randomize the product data
        product.put("id", random.nextLong());
        product.put("name", "Product-" + random.nextInt(10000));
        product.put("description", "This is test product #" + random.nextInt(10000));
        
        // Random price between $5 and $500
        BigDecimal price = new BigDecimal(String.format("%.2f", 5 + random.nextDouble() * 495));
        product.put("price", price);
        
        // Generate a unique SKU
        product.put("sku", "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        // Randomize other attributes
        String[] brands = {"TestBrand", "QualityGoods", "PremiumStuff", "ValueProducts", "TopNotch"};
        product.put("brand", brands[random.nextInt(brands.length)]);
        
        // Random weight between 0.1 and 10 kg
        product.put("weight", new BigDecimal(String.format("%.1f", 0.1 + random.nextDouble() * 9.9)));
        
        // Random dimensions
        int width = 5 + random.nextInt(45);
        int height = 5 + random.nextInt(45);
        int depth = 5 + random.nextInt(25);
        product.put("dimensions", width + "x" + height + "x" + depth);
        
        // Random boolean flags
        product.put("active", random.nextBoolean());
        product.put("featured", random.nextBoolean());
        
        return product;
    }
    
    /**
     * Generates a random string of specified length
     * 
     * @param length The length of the string to generate
     * @return A randomly generated string
     */
    public String generateRandomString(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        
        StringBuilder sb = new StringBuilder(length);
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(chars.length());
            sb.append(chars.charAt(index));
        }
        
        return sb.toString();
    }
}