package com.gradlemedium201.datamodel.mapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.dto.CustomerDto;

/**
 * Specialized mapper for Customer entity and DTO conversions with address handling.
 * This class provides methods to convert between Customer entities and DTOs,
 * handling address fields separately and providing batch conversion capabilities.
 * 
 * @author GradleMedium201
 * @version 1.0
 */
public class CustomerMapper {

    /**
     * Converts a Customer entity to a CustomerDto object.
     * 
     * @param customer The Customer entity to convert
     * @return The corresponding CustomerDto or null if input is null
     */
    public CustomerDto toDto(Customer customer) {
        if (customer == null) {
            return null;
        }

        CustomerDto dto = new CustomerDto();
        dto.setId(customer.getId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setEmail(customer.getEmail());
        dto.setPhoneNumber(customer.getPhoneNumber());
        
        // Address mapping
        dto.setAddress(customer.getAddress());
        dto.setCity(customer.getCity());
        dto.setState(customer.getState());
        dto.setZipCode(customer.getZipCode());
        
        dto.setActive(customer.isActive());
        
        return dto;
    }

    /**
     * Converts a CustomerDto object to a Customer entity.
     * 
     * @param customerDto The CustomerDto to convert
     * @return The corresponding Customer entity or null if input is null
     */
    public Customer toEntity(CustomerDto customerDto) {
        if (customerDto == null) {
            return null;
        }

        Customer customer = new Customer();
        
        // Set ID only if it's provided in the DTO
        if (customerDto.getId() != null) {
            customer.setId(customerDto.getId());
        }
        
        customer.setFirstName(customerDto.getFirstName());
        customer.setLastName(customerDto.getLastName());
        customer.setEmail(customerDto.getEmail());
        customer.setPhoneNumber(customerDto.getPhoneNumber());
        
        // Address mapping
        customer.setAddress(customerDto.getAddress());
        customer.setCity(customerDto.getCity());
        customer.setState(customerDto.getState());
        customer.setZipCode(customerDto.getZipCode());
        
        customer.setActive(customerDto.isActive());
        
        return customer;
    }

    /**
     * Converts a list of Customer entities to a list of CustomerDto objects.
     * 
     * @param customers The list of Customer entities to convert
     * @return A list of corresponding CustomerDto objects
     */
    public List<CustomerDto> toDtos(List<Customer> customers) {
        if (customers == null) {
            return Collections.emptyList();
        }
        
        return customers.stream()
                .filter(Objects::nonNull)
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing Customer entity from a CustomerDto object.
     * This method allows for partial updates where only the non-null fields from the DTO
     * will be applied to the entity.
     * 
     * @param customer The Customer entity to update
     * @param customerDto The CustomerDto containing updated values
     * @throws IllegalArgumentException if customer is null
     */
    public void updateEntityFromDto(Customer customer, CustomerDto customerDto) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer entity cannot be null");
        }
        
        if (customerDto == null) {
            return;
        }
        
        // Update basic information if provided
        if (StringUtils.isNotBlank(customerDto.getFirstName())) {
            customer.setFirstName(customerDto.getFirstName());
        }
        
        if (StringUtils.isNotBlank(customerDto.getLastName())) {
            customer.setLastName(customerDto.getLastName());
        }
        
        if (StringUtils.isNotBlank(customerDto.getEmail())) {
            customer.setEmail(customerDto.getEmail());
        }
        
        // Update contact information if provided
        if (customerDto.getPhoneNumber() != null) {
            customer.setPhoneNumber(customerDto.getPhoneNumber());
        }
        
        // Update address information if provided
        if (customerDto.getAddress() != null) {
            customer.setAddress(customerDto.getAddress());
        }
        
        if (customerDto.getCity() != null) {
            customer.setCity(customerDto.getCity());
        }
        
        if (customerDto.getState() != null) {
            customer.setState(customerDto.getState());
        }
        
        if (customerDto.getZipCode() != null) {
            customer.setZipCode(customerDto.getZipCode());
        }
        
        // Always update active status as it's a boolean
        customer.setActive(customerDto.isActive());
    }
    
    /**
     * Creates a full mailing address string from a Customer entity.
     * 
     * @param customer The Customer entity
     * @return A formatted mailing address string or empty string if address fields are empty
     */
    public String formatMailingAddress(Customer customer) {
        if (customer == null) {
            return "";
        }
        
        StringBuilder address = new StringBuilder();
        
        if (StringUtils.isNotBlank(customer.getAddress())) {
            address.append(customer.getAddress());
        }
        
        if (StringUtils.isNotBlank(customer.getCity())) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(customer.getCity());
        }
        
        if (StringUtils.isNotBlank(customer.getState())) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(customer.getState());
        }
        
        if (StringUtils.isNotBlank(customer.getZipCode())) {
            if (address.length() > 0 && StringUtils.isNotBlank(customer.getState())) {
                address.append(" ");
            } else if (address.length() > 0) {
                address.append(", ");
            }
            address.append(customer.getZipCode());
        }
        
        return address.toString();
    }
    
    /**
     * Creates a full mailing address string from a CustomerDto.
     * 
     * @param customerDto The CustomerDto
     * @return A formatted mailing address string or empty string if address fields are empty
     */
    public String formatMailingAddress(CustomerDto customerDto) {
        if (customerDto == null) {
            return "";
        }
        
        StringBuilder address = new StringBuilder();
        
        if (StringUtils.isNotBlank(customerDto.getAddress())) {
            address.append(customerDto.getAddress());
        }
        
        if (StringUtils.isNotBlank(customerDto.getCity())) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(customerDto.getCity());
        }
        
        if (StringUtils.isNotBlank(customerDto.getState())) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(customerDto.getState());
        }
        
        if (StringUtils.isNotBlank(customerDto.getZipCode())) {
            if (address.length() > 0 && StringUtils.isNotBlank(customerDto.getState())) {
                address.append(" ");
            } else if (address.length() > 0) {
                address.append(", ");
            }
            address.append(customerDto.getZipCode());
        }
        
        return address.toString();
    }
    
    // TODO: Add support for international address formats
    
    // FIXME: Implement date of birth handling between entity and DTO
}