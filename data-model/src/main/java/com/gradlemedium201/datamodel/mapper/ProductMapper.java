package com.gradlemedium201.datamodel.mapper;

import com.gradlemedium201.datamodel.entity.Product;
import com.gradlemedium201.datamodel.dto.ProductDto;

import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Specialized mapper for Product entity and DTO conversions with category association handling.
 * This class provides functionality to convert between Product entities and ProductDto objects,
 * including handling of category information and collections of products.
 *
 * @author gradlemedium201
 */
@Component
public class ProductMapper {
    
    /**
     * Converts a Product entity to a ProductDto object.
     * Maps basic product fields and extracts necessary category information.
     *
     * @param product the product entity to convert
     * @return the corresponding ProductDto object
     */
    public ProductDto toDto(Product product) {
        if (product == null) {
            return null;
        }
        
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setSku(product.getSku());
        dto.setBrand(product.getBrand());
        dto.setActive(product.isActive());
        
        // Handle category information
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }
        
        return dto;
    }
    
    /**
     * Converts a ProductDto object to a Product entity.
     * This method only sets basic product fields.
     * Note: Category association must be handled separately, as this requires
     * fetching the Category entity from the repository.
     *
     * @param productDto the DTO to convert
     * @return the corresponding Product entity
     */
    public Product toEntity(ProductDto productDto) {
        if (productDto == null) {
            return null;
        }
        
        Product product = new Product();
        product.setId(productDto.getId());
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setSku(productDto.getSku());
        product.setBrand(productDto.getBrand());
        product.setActive(productDto.isActive());
        
        // FIXME: Category must be fetched from repository using categoryId
        // This requires access to CategoryRepository which should be injected
        // Category category = categoryRepository.findById(productDto.getCategoryId()).orElse(null);
        // product.setCategory(category);
        
        return product;
    }
    
    /**
     * Converts a list of Product entities to ProductDto objects.
     * This method does not include detailed category information.
     *
     * @param products list of product entities to convert
     * @return list of corresponding ProductDto objects
     */
    public List<ProductDto> toDtos(List<Product> products) {
        if (CollectionUtils.isEmpty(products)) {
            return new ArrayList<>();
        }
        
        return products.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of Product entities to ProductDto objects with complete category information.
     * This version ensures that category details are fully populated in the DTOs.
     *
     * @param products list of product entities to convert
     * @return list of ProductDto objects with complete category information
     */
    public List<ProductDto> toDtosWithCategory(List<Product> products) {
        if (CollectionUtils.isEmpty(products)) {
            return new ArrayList<>();
        }
        
        List<ProductDto> dtos = new ArrayList<>();
        
        for (Product product : products) {
            ProductDto dto = toDto(product);
            
            // Add any additional category information if needed
            if (product.getCategory() != null) {
                // TODO: Add additional category details that might be needed for the UI
                // For example, full category hierarchy path
            }
            
            dtos.add(dto);
        }
        
        return dtos;
    }
    
    /**
     * Updates an existing Product entity with data from a ProductDto.
     * This is useful for partial updates without creating new entity instances.
     *
     * @param product the entity to update
     * @param productDto the DTO containing updated data
     */
    public void updateEntityFromDto(Product product, ProductDto productDto) {
        if (product == null || productDto == null) {
            return;
        }
        
        // Only update fields that are allowed to be modified
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setBrand(productDto.getBrand());
        product.setActive(productDto.isActive());
        
        // SKU updates might require special handling
        if (productDto.getSku() != null && !productDto.getSku().equals(product.getSku())) {
            // TODO: Validate SKU uniqueness before updating
            product.setSku(productDto.getSku());
        }
        
        // FIXME: Category updates would require category repository access
    }
}