package com.gradlemedium201.businesslogic.model;

/**
 * Represents the result of a stock allocation operation.
 * Contains details about the success/failure of the allocation,
 * the quantity allocated, and any error information.
 */
public class AllocationResult {

    private final boolean successful;
    private final Long productId;
    private final int requestedQuantity;
    private final int allocatedQuantity;
    private final String message;

    /**
     * Private constructor used by the builder
     */
    private AllocationResult(boolean successful, Long productId, int requestedQuantity, 
                           int allocatedQuantity, String message) {
        this.successful = successful;
        this.productId = productId;
        this.requestedQuantity = requestedQuantity;
        this.allocatedQuantity = allocatedQuantity;
        this.message = message;
    }

    /**
     * Factory method for creating a successful allocation result
     * 
     * @param productId The product identifier
     * @param quantity The quantity successfully allocated
     * @return A successful AllocationResult
     */
    public static AllocationResult success(Long productId, int quantity) {
        return new AllocationResult(true, productId, quantity, quantity, 
                "Successfully allocated " + quantity + " units of product " + productId);
    }

    /**
     * Factory method for creating a partial allocation result
     * 
     * @param productId The product identifier
     * @param requestedQuantity The quantity initially requested
     * @param allocatedQuantity The quantity actually allocated
     * @return A partial allocation AllocationResult
     */
    public static AllocationResult partial(Long productId, int requestedQuantity, int allocatedQuantity) {
        return new AllocationResult(false, productId, requestedQuantity, allocatedQuantity,
                "Partial allocation: requested " + requestedQuantity + ", allocated " + allocatedQuantity + 
                " units of product " + productId);
    }

    /**
     * Factory method for creating a failed allocation result
     * 
     * @param productId The product identifier
     * @param requestedQuantity The quantity requested
     * @param reason The reason for the failure
     * @return A failed AllocationResult
     */
    public static AllocationResult failure(Long productId, int requestedQuantity, String reason) {
        return new AllocationResult(false, productId, requestedQuantity, 0,
                "Failed to allocate product " + productId + ": " + reason);
    }

    /**
     * Checks if the allocation was fully successful
     * 
     * @return true if allocation was successful, false otherwise
     */
    public boolean isSuccessful() {
        return successful;
    }

    /**
     * Gets the product ID
     * 
     * @return the product ID
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Gets the originally requested quantity
     * 
     * @return the requested quantity
     */
    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    /**
     * Gets the actually allocated quantity
     * 
     * @return the allocated quantity
     */
    public int getAllocatedQuantity() {
        return allocatedQuantity;
    }

    /**
     * Gets the result message
     * 
     * @return the result message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Checks if this is a partial allocation
     * 
     * @return true if some but not all requested quantity was allocated
     */
    public boolean isPartial() {
        return allocatedQuantity > 0 && allocatedQuantity < requestedQuantity;
    }

    @Override
    public String toString() {
        return "AllocationResult{" +
                "successful=" + successful +
                ", productId=" + productId +
                ", requestedQuantity=" + requestedQuantity +
                ", allocatedQuantity=" + allocatedQuantity +
                ", message='" + message + '\'' +
                '}';
    }
}