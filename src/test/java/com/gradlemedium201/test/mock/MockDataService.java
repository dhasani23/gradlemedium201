package com.gradlemedium201.test.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

/**
 * Service for providing mock data for testing purposes.
 * This class generates and caches mock objects for users, orders, and products
 * to be used in test cases.
 */
public class MockDataService {
    
    // Cache for storing generated mock data to avoid recreating objects
    private final Map<String, Object> mockDataCache;
    
    // Collection of data generator functions for different object types
    private final Map<String, Function<Integer, Object>> dataGenerators;
    
    // Random number generator for creating varied mock data
    private final Random random;
    
    // ID generators for different entity types
    private final AtomicLong userIdGenerator;
    private final AtomicLong productIdGenerator;
    private final AtomicLong orderIdGenerator;
    
    /**
     * Constructor initializes the caches, generators and random number generator.
     */
    public MockDataService() {
        this.mockDataCache = new HashMap<>();
        this.dataGenerators = new HashMap<>();
        this.random = new Random();
        
        this.userIdGenerator = new AtomicLong(1);
        this.productIdGenerator = new AtomicLong(1);
        this.orderIdGenerator = new AtomicLong(1);
        
        // Initialize data generators for different entity types
        initializeDataGenerators();
    }
    
    /**
     * Sets up the data generator functions for different entity types.
     */
    private void initializeDataGenerators() {
        dataGenerators.put("user", this::generateMockUsers);
        dataGenerators.put("product", this::generateMockProducts);
        dataGenerators.put("order", this::generateMockOrders);
    }
    
    /**
     * Returns a list of mock user objects.
     * 
     * @param count Number of user objects to generate
     * @return List of mock user objects
     */
    public List<Object> getMockUsers(int count) {
        String cacheKey = "users_" + count;
        
        if (mockDataCache.containsKey(cacheKey)) {
            return (List<Object>) mockDataCache.get(cacheKey);
        }
        
        List<Object> users = generateMockUsers(count);
        mockDataCache.put(cacheKey, users);
        
        return users;
    }
    
    /**
     * Returns a list of mock order objects.
     * 
     * @param count Number of order objects to generate
     * @return List of mock order objects
     */
    public List<Object> getMockOrders(int count) {
        String cacheKey = "orders_" + count;
        
        if (mockDataCache.containsKey(cacheKey)) {
            return (List<Object>) mockDataCache.get(cacheKey);
        }
        
        List<Object> orders = generateMockOrders(count);
        mockDataCache.put(cacheKey, orders);
        
        return orders;
    }
    
    /**
     * Returns a list of mock product objects.
     * 
     * @param count Number of product objects to generate
     * @return List of mock product objects
     */
    public List<Object> getMockProducts(int count) {
        String cacheKey = "products_" + count;
        
        if (mockDataCache.containsKey(cacheKey)) {
            return (List<Object>) mockDataCache.get(cacheKey);
        }
        
        List<Object> products = generateMockProducts(count);
        mockDataCache.put(cacheKey, products);
        
        return products;
    }
    
    /**
     * Clears all cached mock data.
     */
    public void clearMockData() {
        mockDataCache.clear();
    }
    
    /**
     * Generates a list of mock user objects with randomized data.
     * 
     * @param count Number of users to generate
     * @return List of generated user objects
     */
    @SuppressWarnings("unchecked")
    private List<Object> generateMockUsers(int count) {
        List<Object> users = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            Map<String, Object> user = new HashMap<>();
            user.put("id", userIdGenerator.getAndIncrement());
            user.put("firstName", getRandomFirstName());
            user.put("lastName", getRandomLastName());
            user.put("email", generateEmail((String)user.get("firstName"), (String)user.get("lastName")));
            user.put("phoneNumber", generatePhoneNumber());
            user.put("address", getRandomAddress());
            user.put("city", getRandomCity());
            user.put("state", getRandomState());
            user.put("zipCode", generateZipCode());
            user.put("dateOfBirth", LocalDate.now().minusYears(20 + random.nextInt(40)));
            user.put("active", random.nextBoolean());
            user.put("createdDate", LocalDateTime.now().minusDays(random.nextInt(365)));
            user.put("updatedDate", LocalDateTime.now());
            
            users.add(user);
        }
        
        return users;
    }
    
    /**
     * Generates a list of mock product objects with randomized data.
     * 
     * @param count Number of products to generate
     * @return List of generated product objects
     */
    private List<Object> generateMockProducts(int count) {
        List<Object> products = new ArrayList<>();
        
        String[] categories = {"Electronics", "Home & Kitchen", "Books", "Clothing", "Sports"};
        String[] brands = {"TechGiant", "HomeEssentials", "BookHaven", "FashionStyle", "SportsMaster"};
        
        for (int i = 0; i < count; i++) {
            Map<String, Object> product = new HashMap<>();
            product.put("id", productIdGenerator.getAndIncrement());
            product.put("name", "Product-" + UUID.randomUUID().toString().substring(0, 8));
            product.put("description", "This is a description for " + product.get("name"));
            product.put("price", new BigDecimal(10 + random.nextInt(990)));
            product.put("sku", "SKU-" + UUID.randomUUID().toString().substring(0, 6));
            product.put("category", categories[random.nextInt(categories.length)]);
            product.put("brand", brands[random.nextInt(brands.length)]);
            product.put("weight", new BigDecimal(random.nextDouble() * 10).setScale(2, BigDecimal.ROUND_HALF_UP));
            product.put("dimensions", random.nextInt(10) + "x" + random.nextInt(10) + "x" + random.nextInt(10));
            product.put("active", random.nextBoolean());
            product.put("featured", random.nextInt(10) > 7); // 20% chance of being featured
            product.put("createdDate", LocalDateTime.now().minusDays(random.nextInt(180)));
            product.put("updatedDate", LocalDateTime.now().minusDays(random.nextInt(30)));
            
            products.add(product);
        }
        
        return products;
    }
    
    /**
     * Generates a list of mock order objects with randomized data.
     * Uses mock users and products to create realistic orders.
     * 
     * @param count Number of orders to generate
     * @return List of generated order objects
     */
    @SuppressWarnings("unchecked")
    private List<Object> generateMockOrders(int count) {
        List<Object> orders = new ArrayList<>();
        
        // Ensure we have some users and products to reference
        List<Object> users = getMockUsers(5); // Get or generate 5 users
        List<Object> products = getMockProducts(20); // Get or generate 20 products
        
        String[] orderStatuses = {"PENDING", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};
        
        for (int i = 0; i < count; i++) {
            Map<String, Object> order = new HashMap<>();
            order.put("id", orderIdGenerator.getAndIncrement());
            order.put("orderNumber", "ORD-" + System.currentTimeMillis() + "-" + i);
            
            // Randomly select a customer
            Map<String, Object> customer = (Map<String, Object>) users.get(random.nextInt(users.size()));
            order.put("customer", customer);
            
            // Generate order items (1-5 items per order)
            int itemCount = 1 + random.nextInt(5);
            List<Map<String, Object>> orderItems = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            for (int j = 0; j < itemCount; j++) {
                Map<String, Object> product = (Map<String, Object>) products.get(random.nextInt(products.size()));
                int quantity = 1 + random.nextInt(5);
                BigDecimal unitPrice = (BigDecimal) product.get("price");
                BigDecimal itemTotal = unitPrice.multiply(new BigDecimal(quantity));
                
                Map<String, Object> orderItem = new HashMap<>();
                orderItem.put("product", product);
                orderItem.put("quantity", quantity);
                orderItem.put("unitPrice", unitPrice);
                orderItem.put("totalPrice", itemTotal);
                orderItem.put("discount", BigDecimal.ZERO); // No discount for simplicity
                
                orderItems.add(orderItem);
                totalAmount = totalAmount.add(itemTotal);
            }
            
            order.put("orderItems", orderItems);
            order.put("orderDate", LocalDateTime.now().minusDays(random.nextInt(90)));
            order.put("status", orderStatuses[random.nextInt(orderStatuses.length)]);
            order.put("totalAmount", totalAmount);
            
            // Use customer's address for shipping
            order.put("shippingAddress", customer.get("address") + ", " + 
                                         customer.get("city") + ", " + 
                                         customer.get("state") + " " + 
                                         customer.get("zipCode"));
            
            // Add shipping cost and tax
            BigDecimal shippingCost = new BigDecimal(5 + random.nextInt(15));
            BigDecimal tax = totalAmount.multiply(new BigDecimal("0.08")).setScale(2, BigDecimal.ROUND_HALF_UP);
            
            order.put("shippingCost", shippingCost);
            order.put("tax", tax);
            // Update total amount with shipping and tax
            order.put("totalAmount", totalAmount.add(shippingCost).add(tax));
            
            order.put("createdDate", order.get("orderDate"));
            order.put("updatedDate", LocalDateTime.now());
            
            orders.add(order);
        }
        
        return orders;
    }
    
    // Helper methods for generating random data
    
    private String getRandomFirstName() {
        String[] firstNames = {"John", "Jane", "Michael", "Emily", "David", "Sarah", "Robert", "Lisa", 
                              "William", "Elizabeth", "James", "Mary", "Joseph", "Patricia", "Thomas", "Jennifer"};
        return firstNames[random.nextInt(firstNames.length)];
    }
    
    private String getRandomLastName() {
        String[] lastNames = {"Smith", "Johnson", "Williams", "Jones", "Brown", "Davis", "Miller", "Wilson", 
                             "Moore", "Taylor", "Anderson", "Thomas", "Jackson", "White", "Harris", "Martin"};
        return lastNames[random.nextInt(lastNames.length)];
    }
    
    private String generateEmail(String firstName, String lastName) {
        String[] domains = {"gmail.com", "yahoo.com", "hotmail.com", "outlook.com", "example.com"};
        return firstName.toLowerCase() + "." + lastName.toLowerCase() + "@" + domains[random.nextInt(domains.length)];
    }
    
    private String generatePhoneNumber() {
        return String.format("(%03d) %03d-%04d", 
            random.nextInt(800) + 200, // Area code between 200-999
            random.nextInt(800) + 100, // Exchange code between 100-899
            random.nextInt(10000));    // Line number between 0000-9999
    }
    
    private String getRandomAddress() {
        String[] streets = {"Main St", "Oak Ave", "Maple Dr", "Cedar Ln", "Pine Rd", "Elm Blvd"};
        return (100 + random.nextInt(9900)) + " " + streets[random.nextInt(streets.length)];
    }
    
    private String getRandomCity() {
        String[] cities = {"New York", "Los Angeles", "Chicago", "Houston", "Phoenix", "Philadelphia", 
                          "San Antonio", "San Diego", "Dallas", "San Jose", "Austin", "Jacksonville"};
        return cities[random.nextInt(cities.length)];
    }
    
    private String getRandomState() {
        String[] states = {"AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA", "HI", "ID", 
                          "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD", "MA", "MI", "MN", "MS"};
        return states[random.nextInt(states.length)];
    }
    
    private String generateZipCode() {
        return String.format("%05d", random.nextInt(100000));
    }
}