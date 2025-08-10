package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.businesslogic.repository.CustomerRepository;
import com.gradlemedium201.businesslogic.repository.OrderRepository;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for administrative functions including user management,
 * system monitoring, and reporting.
 */
@Service
public class AdminService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private InventoryService inventoryService;

    /**
     * Get system statistics including order counts, customer counts, and inventory status.
     * 
     * @return Map containing system statistics
     */
    public Map<String, Object> getSystemStats() {
        logger.info("Collecting system statistics");
        Map<String, Object> stats = new HashMap<>();
        
        // Get order counts
        long totalOrders = orderRepository.count();
        long pendingOrders = orderRepository.findPendingOrders().size();
        
        // Get customer counts
        long totalCustomers = customerRepository.count();
        long activeCustomers = customerRepository.findActiveCustomers().size();
        
        // Get inventory stats
        int lowStockItems = inventoryService.findLowStockItems(10).size();
        int outOfStockItems = inventoryService.findOutOfStockItems().size();
        
        // Collect all stats
        stats.put("totalOrders", totalOrders);
        stats.put("pendingOrders", pendingOrders);
        stats.put("totalCustomers", totalCustomers);
        stats.put("activeCustomers", activeCustomers);
        stats.put("lowStockItems", lowStockItems);
        stats.put("outOfStockItems", outOfStockItems);
        stats.put("systemTime", LocalDate.now());
        
        logger.info("System statistics collected: {}", stats);
        return stats;
    }
    
    /**
     * Get all customers with pagination support.
     * 
     * @param page The page number (zero-based)
     * @param size The page size
     * @return Page of customers
     */
    public Page<Customer> getAllCustomers(int page, int size) {
        logger.info("Retrieving customers page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return customerRepository.findAll(pageable);
    }
    
    /**
     * Get all orders with pagination support.
     * 
     * @param page The page number (zero-based)
     * @param size The page size
     * @return Page of orders
     */
    public Page<Order> getAllOrders(int page, int size) {
        logger.info("Retrieving orders page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return orderRepository.findAll(pageable);
    }
    
    /**
     * Generate sales report for the specified date range.
     * 
     * @param startDate Start date of the report period
     * @param endDate End date of the report period
     * @return Map containing sales report data
     */
    public Map<String, Object> generateSalesReport(LocalDate startDate, LocalDate endDate) {
        logger.info("Generating sales report from {} to {}", startDate, endDate);
        Map<String, Object> report = new HashMap<>();
        
        // Get orders in date range
        List<Order> orders = orderRepository.findByOrderDateRange(startDate, endDate);
        
        // Calculate total sales
        double totalSales = orders.stream()
                .mapToDouble(order -> order.getTotalAmount().doubleValue())
                .sum();
        
        // Group by day
        Map<LocalDate, Double> salesByDay = new HashMap<>();
        orders.forEach(order -> {
            LocalDateTime orderDate = order.getOrderDate();
            LocalDate orderLocalDate = orderDate.toLocalDate();
            salesByDay.put(orderLocalDate, 
                    salesByDay.getOrDefault(orderLocalDate, 0.0) + order.getTotalAmount().doubleValue());
        });
        
        // Compile report
        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("totalOrders", orders.size());
        report.put("totalSales", totalSales);
        report.put("salesByDay", salesByDay);
        
        logger.info("Sales report generated: {} orders, ${} total sales", orders.size(), totalSales);
        return report;
    }
}