package com.gradlemedium201.webservices.controller;

import com.gradlemedium201.businesslogic.service.AdminService;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.webservices.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for administrative functions including user management,
 * system monitoring, and reporting.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final Logger logger;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
        this.logger = LoggerFactory.getLogger(AdminController.class);
    }

    /**
     * Get system statistics and health information.
     *
     * @return ResponseEntity containing system statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse> getSystemStats() {
        logger.info("Request received for system statistics");
        try {
            Map<String, Object> stats = adminService.getSystemStats();
            logger.info("System statistics retrieved successfully");
            return new ResponseEntity<>(
                    ApiResponse.success("System statistics retrieved successfully", stats),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            logger.error("Error retrieving system statistics: {}", e.getMessage(), e);
            return new ResponseEntity<>(
                    ApiResponse.error("Failed to retrieve system statistics: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    /**
     * Get all customers with pagination.
     *
     * @param page Page number (zero-based)
     * @param size Page size
     * @return ResponseEntity containing paginated list of customers
     */
    @GetMapping("/customers")
    public ResponseEntity<ApiResponse> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Request received for customers - page: {}, size: {}", page, size);
        
        try {
            // Validate pagination parameters
            if (page < 0 || size <= 0 || size > 100) {
                logger.warn("Invalid pagination parameters - page: {}, size: {}", page, size);
                return new ResponseEntity<>(
                        ApiResponse.error("Invalid pagination parameters. Page must be >= 0 and size must be between 1 and 100."),
                        HttpStatus.BAD_REQUEST
                );
            }
            
            Page<Customer> customers = adminService.getAllCustomers(page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("customers", customers.getContent());
            response.put("currentPage", customers.getNumber());
            response.put("totalItems", customers.getTotalElements());
            response.put("totalPages", customers.getTotalPages());
            
            logger.info("Retrieved {} customers (page {}/{})",
                    customers.getNumberOfElements(), page + 1, customers.getTotalPages());
            
            return new ResponseEntity<>(
                    ApiResponse.success("Customers retrieved successfully", response),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            logger.error("Error retrieving customers: {}", e.getMessage(), e);
            return new ResponseEntity<>(
                    ApiResponse.error("Failed to retrieve customers: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    /**
     * Get all orders with pagination.
     *
     * @param page Page number (zero-based)
     * @param size Page size
     * @return ResponseEntity containing paginated list of orders
     */
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Request received for orders - page: {}, size: {}", page, size);
        
        try {
            // Validate pagination parameters
            if (page < 0 || size <= 0 || size > 100) {
                logger.warn("Invalid pagination parameters - page: {}, size: {}", page, size);
                return new ResponseEntity<>(
                        ApiResponse.error("Invalid pagination parameters. Page must be >= 0 and size must be between 1 and 100."),
                        HttpStatus.BAD_REQUEST
                );
            }
            
            Page<Order> orders = adminService.getAllOrders(page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("orders", orders.getContent());
            response.put("currentPage", orders.getNumber());
            response.put("totalItems", orders.getTotalElements());
            response.put("totalPages", orders.getTotalPages());
            
            logger.info("Retrieved {} orders (page {}/{})",
                    orders.getNumberOfElements(), page + 1, orders.getTotalPages());
            
            return new ResponseEntity<>(
                    ApiResponse.success("Orders retrieved successfully", response),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            logger.error("Error retrieving orders: {}", e.getMessage(), e);
            return new ResponseEntity<>(
                    ApiResponse.error("Failed to retrieve orders: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    /**
     * Generate sales report for date range.
     *
     * @param startDate Start date of report period (format: yyyy-MM-dd)
     * @param endDate End date of report period (format: yyyy-MM-dd)
     * @return ResponseEntity containing sales report data
     */
    @GetMapping("/reports/sales")
    public ResponseEntity<ApiResponse> generateSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        logger.info("Request received for sales report from {} to {}", startDate, endDate);
        
        try {
            // Validate date range
            if (startDate.isAfter(endDate)) {
                logger.warn("Invalid date range: {} to {}", startDate, endDate);
                return new ResponseEntity<>(
                        ApiResponse.error("Start date cannot be after end date"),
                        HttpStatus.BAD_REQUEST
                );
            }
            
            // Maximum report period is 1 year to prevent performance issues
            if (startDate.plusYears(1).isBefore(endDate)) {
                logger.warn("Date range too large: {} to {}", startDate, endDate);
                return new ResponseEntity<>(
                        ApiResponse.error("Date range cannot exceed 1 year"),
                        HttpStatus.BAD_REQUEST
                );
            }
            
            Map<String, Object> report = adminService.generateSalesReport(startDate, endDate);
            
            logger.info("Sales report generated successfully for period {} to {}", startDate, endDate);
            
            return new ResponseEntity<>(
                    ApiResponse.success("Sales report generated successfully", report),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            logger.error("Error generating sales report: {}", e.getMessage(), e);
            return new ResponseEntity<>(
                    ApiResponse.error("Failed to generate sales report: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    // FIXME: Add endpoint for system health check with detailed diagnostics
    
    // TODO: Implement user management endpoints (create/update/delete admin users)
    
    // TODO: Add endpoints for system configuration management
}