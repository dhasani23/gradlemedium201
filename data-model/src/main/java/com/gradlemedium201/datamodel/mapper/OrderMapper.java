package com.gradlemedium201.datamodel.mapper;

import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.OrderItem;
import com.gradlemedium201.datamodel.dto.OrderDto;
import com.gradlemedium201.datamodel.dto.OrderItemDto;
import com.gradlemedium201.datamodel.dto.CustomerDto;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Specialized mapper for Order entity and DTO conversions with complex order item handling.
 * This mapper handles the bidirectional conversion between Order entities and OrderDto objects,
 * including proper handling of nested relationships like order items and customer information.
 */
public class OrderMapper {

    /**
     * Converts an Order entity to an OrderDto without order items.
     * This method provides a basic conversion without nested order items.
     *
     * @param order The Order entity to convert
     * @return The corresponding OrderDto (or null if input is null)
     */
    public OrderDto toDto(Order order) {
        if (order == null) {
            return null;
        }

        OrderDto orderDto = new OrderDto();
        orderDto.setId(order.getId());
        orderDto.setOrderNumber(order.getOrderNumber());
        orderDto.setOrderDate(order.getOrderDate());
        orderDto.setStatus(order.getStatus());
        orderDto.setTotalAmount(order.getTotalAmount());
        orderDto.setShippingCost(order.getShippingCost());
        
        // Map customer if present
        if (order.getCustomer() != null) {
            CustomerDto customerDto = EntityMapper.mapToDto(order.getCustomer(), CustomerDto.class);
            orderDto.setCustomerDto(customerDto);
        }
        
        return orderDto;
    }

    /**
     * Converts an Order entity to an OrderDto including all order items.
     * This method provides a complete conversion with nested order items.
     *
     * @param order The Order entity to convert with items
     * @return The corresponding OrderDto with order items (or null if input is null)
     */
    public OrderDto toDtoWithItems(Order order) {
        if (order == null) {
            return null;
        }

        // Get basic DTO without items
        OrderDto orderDto = toDto(order);
        
        // Add order items if present
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            List<OrderItemDto> orderItemDtos = mapOrderItems(order.getOrderItems());
            orderDto.setOrderItems(orderItemDtos);
        }
        
        // Recalculate total amount to ensure consistency
        orderDto.calculateTotalAmount();
        
        return orderDto;
    }

    /**
     * Converts a list of Order entities to OrderDtos.
     * This method converts a collection of Order entities to DTOs without their items.
     *
     * @param orders List of Order entities to convert
     * @return List of corresponding OrderDtos (empty list if input is null)
     */
    public List<OrderDto> toDtos(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }
        
        return orders.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts an OrderDto to an Order entity.
     * This method provides conversion from DTO to entity with proper relationship handling.
     *
     * @param orderDto The OrderDto to convert
     * @return The corresponding Order entity (or null if input is null)
     */
    public Order toEntity(OrderDto orderDto) {
        if (orderDto == null) {
            return null;
        }

        // Create a new order entity or use EntityMapper for basic mapping
        Order order = new Order();
        
        // Set basic fields
        order.setId(orderDto.getId());
        order.setOrderNumber(orderDto.getOrderNumber());
        order.setOrderDate(orderDto.getOrderDate());
        order.setStatus(orderDto.getStatus());
        order.setTotalAmount(orderDto.getTotalAmount());
        order.setShippingCost(orderDto.getShippingCost());
        
        // For customer, we need to set only the reference as we expect it to be already in the database
        // A CustomerMapper would be used in a real scenario to properly map the customer
        // FIXME: Handle customer mapping properly, possibly by ID lookup
        if (orderDto.getCustomerDto() != null) {
            // This is a simplified approach - in real applications, we might need to look up the customer
            // or use a dedicated CustomerMapper
            order.setCustomer(EntityMapper.mapToEntity(orderDto.getCustomerDto(), 
                                                      com.gradlemedium201.datamodel.entity.Customer.class));
        }
        
        // Map order items if present
        if (orderDto.getOrderItems() != null && !orderDto.getOrderItems().isEmpty()) {
            for (OrderItemDto itemDto : orderDto.getOrderItems()) {
                OrderItem orderItem = EntityMapper.mapToEntity(itemDto, OrderItem.class);
                // Set bi-directional relationship
                order.addOrderItem(orderItem);
            }
        }
        
        return order;
    }
    
    /**
     * Helper method to map a set of OrderItem entities to a list of OrderItemDto objects.
     *
     * @param orderItems Set of OrderItem entities to convert
     * @return List of corresponding OrderItemDto objects
     */
    private List<OrderItemDto> mapOrderItems(List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<OrderItemDto> orderItemDtos = new ArrayList<>(orderItems.size());
        
        for (OrderItem item : orderItems) {
            OrderItemDto itemDto = EntityMapper.mapToDto(item, OrderItemDto.class);
            
            // Handle product mapping - in a real application, we would use ProductMapper
            if (item.getProduct() != null) {
                itemDto.setProductDto(EntityMapper.mapToDto(item.getProduct(), 
                                                           com.gradlemedium201.datamodel.dto.ProductDto.class));
            }
            
            orderItemDtos.add(itemDto);
        }
        
        return orderItemDtos;
    }
    
    /**
     * Helper method to convert a list of OrderDtos to Order entities.
     * Useful for batch operations.
     *
     * @param orderDtos List of OrderDto objects to convert
     * @return List of corresponding Order entities
     */
    public List<Order> toEntities(List<OrderDto> orderDtos) {
        if (orderDtos == null || orderDtos.isEmpty()) {
            return new ArrayList<>();
        }
        
        return orderDtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of Order entities to OrderDtos with full item details.
     * This method converts a collection of Order entities to DTOs including their items.
     *
     * @param orders List of Order entities to convert with items
     * @return List of corresponding OrderDtos with items (empty list if input is null)
     */
    public List<OrderDto> toDtosWithItems(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }
        
        return orders.stream()
                .map(this::toDtoWithItems)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing Order entity with values from an OrderDto.
     * Useful for partial updates without replacing the entire entity.
     *
     * @param existingOrder The existing Order entity to update
     * @param orderDto The OrderDto containing new values
     * @return The updated Order entity
     */
    public Order updateEntityFromDto(Order existingOrder, OrderDto orderDto) {
        if (existingOrder == null || orderDto == null) {
            return existingOrder;
        }
        
        // Update basic fields
        if (orderDto.getOrderNumber() != null) {
            existingOrder.setOrderNumber(orderDto.getOrderNumber());
        }
        if (orderDto.getOrderDate() != null) {
            existingOrder.setOrderDate(orderDto.getOrderDate());
        }
        if (orderDto.getStatus() != null) {
            existingOrder.setStatus(orderDto.getStatus());
        }
        if (orderDto.getTotalAmount() != null) {
            existingOrder.setTotalAmount(orderDto.getTotalAmount());
        }
        if (orderDto.getShippingCost() != null) {
            existingOrder.setShippingCost(orderDto.getShippingCost());
        }
        
        // TODO: Implement more sophisticated update logic for order items
        
        return existingOrder;
    }
}