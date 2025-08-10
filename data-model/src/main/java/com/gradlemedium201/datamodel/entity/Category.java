package com.gradlemedium201.datamodel.entity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Category entity representing product categories.
 */
@Entity
public class Category {
    
    @Id
    @GeneratedValue
    private Long id;
    
    private String name;
    private String description;
    private boolean active = true;
    private Integer sortOrder;
    
    @ManyToOne
    private Category parentCategory;
    
    @OneToMany(mappedBy = "category")
    private List<Product> products = new ArrayList<>();
    
    @OneToMany(mappedBy = "parentCategory")
    private List<Category> childCategories = new ArrayList<>();
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public List<Product> getProducts() {
        return products;
    }
    
    public void setProducts(List<Product> products) {
        this.products = products;
    }
    
    public void addProduct(Product product) {
        products.add(product);
        product.setCategory(this);
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public Category getParentCategory() {
        return parentCategory;
    }
    
    public void setParentCategory(Category parentCategory) {
        this.parentCategory = parentCategory;
    }
    
    public List<Category> getChildCategories() {
        return childCategories;
    }
    
    public void setChildCategories(List<Category> childCategories) {
        this.childCategories = childCategories;
    }
    
    public void addChildCategory(Category childCategory) {
        childCategories.add(childCategory);
        childCategory.setParentCategory(this);
    }
}