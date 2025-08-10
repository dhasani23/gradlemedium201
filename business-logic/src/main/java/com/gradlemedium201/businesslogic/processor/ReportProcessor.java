package com.gradlemedium201.businesslogic.processor;

import com.gradlemedium201.businesslogic.model.report.*;
import com.gradlemedium201.businesslogic.service.CustomerService;
import com.gradlemedium201.businesslogic.service.InventoryService;
import com.gradlemedium201.businesslogic.service.OrderService;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Inventory;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.Product;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Processor for generating business reports including sales reports, inventory reports,
 * and customer analytics.
 * 
 * This class aggregates data from multiple services to generate comprehensive business
 * insights for management decision making.
 */
@Component
public class ReportProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportProcessor.class);
    
    private final OrderService orderService;
    private final CustomerService customerService;
    private final InventoryService inventoryService;
    
    /**
     * Constructs a new ReportProcessor with necessary services injected.
     * 
     * @param orderService Service for order operations
     * @param customerService Service for customer operations
     * @param inventoryService Service for inventory operations
     */
    @Autowired
    public ReportProcessor(OrderService orderService, CustomerService customerService, InventoryService inventoryService) {
        this.orderService = orderService;
        this.customerService = customerService;
        this.inventoryService = inventoryService;
    }
    
    /**
     * Generate sales report for the specified date range.
     * 
     * @param startDate Start date for report period (inclusive)
     * @param endDate End date for report period (inclusive)
     * @return SalesReport containing aggregated sales data for the period
     */
    public SalesReport generateSalesReport(LocalDate startDate, LocalDate endDate) {
        logger.info("Generating sales report from {} to {}", startDate, endDate);
        
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        
        // Fetch orders for the date range
        List<Order> orders = orderService.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Calculate total sales
        BigDecimal totalSales = calculateTotalSales(orders);
        
        // Calculate daily sales
        Map<LocalDate, BigDecimal> dailySales = calculateDailySales(orders);
        
        // Calculate top selling products
        List<ProductSalesSummary> topSellingProducts = calculateTopSellingProducts(orders, 10);
        
        // Create and return the report
        SalesReport report = new SalesReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalSales(totalSales);
        report.setOrderCount(orders.size());
        report.setDailySales(dailySales);
        report.setTopSellingProducts(topSellingProducts);
        
        // Calculate average order value
        if (!orders.isEmpty()) {
            BigDecimal averageOrderValue = totalSales.divide(new BigDecimal(orders.size()), 2, BigDecimal.ROUND_HALF_UP);
            report.setAverageOrderValue(averageOrderValue);
        } else {
            report.setAverageOrderValue(BigDecimal.ZERO);
        }
        
        return report;
    }
    
    /**
     * Generate current inventory status report.
     * 
     * @return InventoryReport containing current inventory levels and status
     */
    public InventoryReport generateInventoryReport() {
        logger.info("Generating current inventory status report");
        
        List<Inventory> inventoryItems = inventoryService.getAllInventory();
        
        // Create inventory items summary
        List<InventoryItemSummary> itemSummaries = inventoryItems.stream()
                .map(item -> {
                    InventoryItemSummary summary = new InventoryItemSummary();
                    Product product = item.getProduct();
                    
                    summary.setProductId(product.getId());
                    summary.setProductName(product.getName());
                    summary.setProductSku(product.getSku());
                    summary.setQuantityOnHand(item.getQuantityOnHand());
                    summary.setReservedQuantity(item.getReservedQuantity());
                    summary.setAvailableQuantity(item.getAvailableQuantity());
                    summary.setReorderLevel(item.getReorderLevel());
                    summary.setReorderNeeded(item.isReorderNeeded());
                    
                    return summary;
                })
                .collect(Collectors.toList());
        
        // Calculate inventory metrics
        long totalItems = itemSummaries.stream()
                .mapToInt(InventoryItemSummary::getQuantityOnHand)
                .sum();
        
        long lowStockItems = itemSummaries.stream()
                .filter(InventoryItemSummary::isReorderNeeded)
                .count();
        
        // Create and return the report
        InventoryReport report = new InventoryReport();
        report.setGenerationDate(LocalDate.now());
        report.setInventoryItems(itemSummaries);
        report.setTotalProducts(itemSummaries.size());
        report.setTotalItemsCount(totalItems);
        report.setLowStockItemsCount(lowStockItems);
        
        return report;
    }
    
    /**
     * Generate customer analytics report for the specified period.
     * 
     * @param period Reporting period
     * @return CustomerAnalyticsReport containing customer behavior analytics
     */
    public CustomerAnalyticsReport generateCustomerAnalytics(ReportPeriod period) {
        logger.info("Generating customer analytics for period: {}", period);
        
        LocalDate startDate;
        LocalDate endDate = LocalDate.now();
        
        // Determine date range based on reporting period
        switch (period) {
            case LAST_30_DAYS:
                startDate = endDate.minusDays(30);
                break;
            case LAST_90_DAYS:
                startDate = endDate.minusDays(90);
                break;
            case LAST_6_MONTHS:
                startDate = endDate.minusMonths(6);
                break;
            case LAST_12_MONTHS:
                startDate = endDate.minusMonths(12);
                break;
            default:
                throw new IllegalArgumentException("Unsupported report period");
        }
        
        // Get customers and orders for the period
        List<Customer> customers = customerService.findAllActiveCustomers();
        List<Order> orders = orderService.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Calculate customer metrics
        int newCustomers = (int) customers.stream()
                .filter(c -> c.getCreatedDate().isAfter(startDate.atStartOfDay()))
                .count();
        
        // Calculate customer retention rate
        // TODO: Implement a more sophisticated retention rate calculation
        double retentionRate = 0.0;
        if (!customers.isEmpty()) {
            // Simplified calculation - ratio of customers with more than one order
            Map<Long, Long> customerOrderCounts = orders.stream()
                    .collect(Collectors.groupingBy(
                            order -> order.getCustomer().getId(),
                            Collectors.counting()));
            
            long repeatCustomers = customerOrderCounts.values().stream()
                    .filter(count -> count > 1)
                    .count();
            
            retentionRate = (double) repeatCustomers / customers.size() * 100.0;
        }
        
        // Customer spending analysis
        Map<Long, List<Order>> customerOrders = orders.stream()
                .collect(Collectors.groupingBy(order -> order.getCustomer().getId()));
        
        List<CustomerSpendingSummary> topSpenders = new ArrayList<>();
        
        // Use a simpler for-each loop instead of lambda to avoid effectively final issues
        for (Map.Entry<Long, List<Order>> entry : customerOrders.entrySet()) {
            Long customerId = entry.getKey();
            List<Order> customerOrdersList = entry.getValue();
            
            BigDecimal totalSpent = customerOrdersList.stream()
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Customer customer = customerService.findById(customerId);
            if (customer != null) {
                CustomerSpendingSummary summary = new CustomerSpendingSummary();
                summary.setCustomerId(customerId);
                summary.setCustomerName(customer.getFullName());
                summary.setOrderCount(customerOrdersList.size());
                summary.setTotalSpent(totalSpent);
                
                if (!customerOrdersList.isEmpty()) {
                    BigDecimal averageOrderValue = totalSpent.divide(
                            new BigDecimal(customerOrdersList.size()), 2, BigDecimal.ROUND_HALF_UP);
                    summary.setAverageOrderValue(averageOrderValue);
                } else {
                    summary.setAverageOrderValue(BigDecimal.ZERO);
                }
                
                topSpenders.add(summary);
            }
        }
        
        // Sort and limit to top 10 spenders
        topSpenders.sort((a, b) -> b.getTotalSpent().compareTo(a.getTotalSpent()));
        if (topSpenders.size() > 10) {
            topSpenders = topSpenders.subList(0, 10);
        }
        
        // Create and return the report
        CustomerAnalyticsReport report = new CustomerAnalyticsReport();
        report.setPeriod(period);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalCustomers(customers.size());
        report.setNewCustomers(newCustomers);
        report.setRetentionRate(retentionRate);
        report.setTopSpenders(topSpenders);
        
        return report;
    }
    
    /**
     * Generate product performance report for the specified date range.
     * 
     * @param startDate Start date for report period (inclusive)
     * @param endDate End date for report period (inclusive)
     * @return ProductPerformanceReport containing product sales and performance metrics
     */
    public ProductPerformanceReport generateProductPerformanceReport(LocalDate startDate, LocalDate endDate) {
        logger.info("Generating product performance report from {} to {}", startDate, endDate);
        
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        
        // Fetch orders for the date range
        List<Order> orders = orderService.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Calculate product sales data
        Map<Long, ProductPerformanceData> productPerformanceMap = new HashMap<>();
        
        orders.forEach(order -> {
            order.getOrderItems().forEach(item -> {
                Long productId = item.getProduct().getId();
                ProductPerformanceData data = productPerformanceMap.computeIfAbsent(productId, k -> {
                    ProductPerformanceData newData = new ProductPerformanceData();
                    newData.setProductId(productId);
                    newData.setProductName(item.getProduct().getName());
                    newData.setProductSku(item.getProduct().getSku());
                    newData.setQuantitySold(0);
                    newData.setRevenue(BigDecimal.ZERO);
                    return newData;
                });
                
                // Update sales data
                data.setQuantitySold(data.getQuantitySold() + item.getQuantity());
                data.setRevenue(data.getRevenue().add(item.getTotalPrice()));
            });
        });
        
        // Convert to list and sort by revenue
        List<ProductPerformanceData> productPerformanceList = new ArrayList<>(productPerformanceMap.values());
        productPerformanceList.sort((a, b) -> b.getRevenue().compareTo(a.getRevenue()));
        
        // Calculate category performance if available
        // FIXME: Implement category-based analysis when category data structure is available
        
        // Create and return the report
        ProductPerformanceReport report = new ProductPerformanceReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setProductData(productPerformanceList);
        report.setTotalProducts(productPerformanceList.size());
        
        // Calculate totals
        BigDecimal totalRevenue = productPerformanceList.stream()
                .map(ProductPerformanceData::getRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        int totalQuantitySold = productPerformanceList.stream()
                .mapToInt(ProductPerformanceData::getQuantitySold)
                .sum();
                
        report.setTotalRevenue(totalRevenue);
        report.setTotalQuantitySold(totalQuantitySold);
        
        return report;
    }
    
    /**
     * Generate monthly financial summary for the specified month and year.
     * 
     * @param month Month (1-12)
     * @param year Year
     * @return FinancialSummary containing financial data for the month
     */
    public FinancialSummary generateFinancialSummary(int month, int year) {
        logger.info("Generating financial summary for {}/{}", month, year);
        
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }
        
        // Define the month range
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        // Fetch orders for the month
        List<Order> orders = orderService.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Calculate revenue
        BigDecimal totalRevenue = calculateTotalSales(orders);
        
        // Calculate shipping costs
        BigDecimal totalShippingCost = orders.stream()
                .map(Order::getShippingCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate taxes
        BigDecimal totalTax = orders.stream()
                .map(Order::getTax)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // TODO: Fetch actual cost data when available
        // For now, estimate costs as 60% of revenue
        BigDecimal estimatedCosts = totalRevenue.multiply(new BigDecimal("0.60"));
        
        // Calculate profit
        BigDecimal grossProfit = totalRevenue.subtract(estimatedCosts);
        
        // Calculate profit margin
        double profitMargin = 0.0;
        if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            profitMargin = grossProfit.divide(totalRevenue, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .doubleValue();
        }
        
        // Create and return the financial summary
        FinancialSummary summary = new FinancialSummary();
        summary.setMonth(Month.of(month));
        summary.setYear(year);
        summary.setTotalRevenue(totalRevenue);
        summary.setTotalCosts(estimatedCosts);
        summary.setGrossProfit(grossProfit);
        summary.setProfitMargin(profitMargin);
        summary.setOrderCount(orders.size());
        summary.setTotalShippingCost(totalShippingCost);
        summary.setTotalTax(totalTax);
        
        return summary;
    }
    
    //------------------------ Helper methods ------------------------//
    
    /**
     * Calculate total sales from a list of orders.
     *
     * @param orders List of orders
     * @return Total sales amount
     */
    private BigDecimal calculateTotalSales(List<Order> orders) {
        return orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Calculate daily sales from a list of orders.
     * 
     * @param orders List of orders
     * @return Map of daily sales with date as key and sales amount as value
     */
    private Map<LocalDate, BigDecimal> calculateDailySales(List<Order> orders) {
        Map<LocalDate, BigDecimal> dailySales = new HashMap<>();
        
        orders.forEach(order -> {
            LocalDate orderDate = order.getOrderDate().toLocalDate();
            BigDecimal currentAmount = dailySales.getOrDefault(orderDate, BigDecimal.ZERO);
            dailySales.put(orderDate, currentAmount.add(order.getTotalAmount()));
        });
        
        return dailySales;
    }
    
    /**
     * Calculate top selling products from a list of orders.
     *
     * @param orders List of orders
     * @param limit Number of top products to include
     * @return List of top selling product summaries
     */
    private List<ProductSalesSummary> calculateTopSellingProducts(List<Order> orders, int limit) {
        Map<Long, ProductSalesSummary> productSalesMap = new HashMap<>();
        
        orders.forEach(order -> {
            order.getOrderItems().forEach(item -> {
                Long productId = item.getProduct().getId();
                ProductSalesSummary summary = productSalesMap.computeIfAbsent(productId, k -> {
                    ProductSalesSummary newSummary = new ProductSalesSummary();
                    newSummary.setProductId(productId);
                    newSummary.setProductName(item.getProduct().getName());
                    newSummary.setQuantitySold(0);
                    newSummary.setRevenue(BigDecimal.ZERO);
                    return newSummary;
                });
                
                summary.setQuantitySold(summary.getQuantitySold() + item.getQuantity());
                summary.setRevenue(summary.getRevenue().add(item.getTotalPrice()));
            });
        });
        
        return productSalesMap.values().stream()
                .sorted((a, b) -> b.getQuantitySold() - a.getQuantitySold())
                .limit(limit)
                .collect(Collectors.toList());
    }
}