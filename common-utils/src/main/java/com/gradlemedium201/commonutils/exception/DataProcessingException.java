package com.gradlemedium201.commonutils.exception;

/**
 * Custom exception for data processing operations including parsing and transformation errors.
 * This exception tracks additional context like the processing step and input data that caused the error.
 *
 * @author gradlemedium201
 * @version 1.0
 */
public class DataProcessingException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Processing step where the exception occurred
     */
    private String processingStep;
    
    /**
     * Input data that caused the processing error
     */
    private String inputData;
    
    /**
     * Constructs a new DataProcessingException with the specified message.
     *
     * @param message the detail message
     */
    public DataProcessingException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new DataProcessingException with the specified message and processing step.
     *
     * @param message the detail message
     * @param processingStep the processing step where the error occurred
     */
    public DataProcessingException(String message, String processingStep) {
        super(message);
        this.processingStep = processingStep;
    }
    
    /**
     * Constructs a new DataProcessingException with the specified message, processing step, and input data.
     *
     * @param message the detail message
     * @param processingStep the processing step where the error occurred
     * @param inputData the input data that caused the error
     */
    public DataProcessingException(String message, String processingStep, String inputData) {
        super(message);
        this.processingStep = processingStep;
        this.inputData = inputData;
    }
    
    /**
     * Constructs a new DataProcessingException with the specified message, cause, and processing step.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     * @param processingStep the processing step where the error occurred
     */
    public DataProcessingException(String message, Throwable cause, String processingStep) {
        super(message, cause);
        this.processingStep = processingStep;
    }
    
    /**
     * Constructs a new DataProcessingException with the specified message, cause, processing step, and input data.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     * @param processingStep the processing step where the error occurred
     * @param inputData the input data that caused the error
     */
    public DataProcessingException(String message, Throwable cause, String processingStep, String inputData) {
        super(message, cause);
        this.processingStep = processingStep;
        this.inputData = inputData;
    }
    
    /**
     * Constructs a new DataProcessingException with the specified message, error code, and processing step.
     *
     * @param message the detail message
     * @param errorCode the error code associated with this exception
     * @param processingStep the processing step where the error occurred
     */
    public DataProcessingException(String message, String errorCode, String processingStep, boolean dummy) {
        super(message, errorCode);
        this.processingStep = processingStep;
    }
    
    /**
     * Gets the processing step where the error occurred.
     *
     * @return the processing step where the error occurred, may be null if not specified
     */
    public String getProcessingStep() {
        return processingStep;
    }
    
    /**
     * Gets the input data that caused the error.
     *
     * @return the input data that caused the error, may be null if not specified
     */
    public String getInputData() {
        return inputData;
    }
    
    /**
     * Sets the processing step where the error occurred.
     *
     * @param processingStep the processing step to set
     */
    public void setProcessingStep(String processingStep) {
        this.processingStep = processingStep;
    }
    
    /**
     * Sets the input data that caused the error.
     *
     * @param inputData the input data to set
     */
    public void setInputData(String inputData) {
        this.inputData = inputData;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        
        if (processingStep != null) {
            sb.append(" [processingStep=").append(processingStep).append("]");
        }
        
        if (inputData != null) {
            // Only include a preview of input data to avoid very long exception messages
            String dataPreview = inputData.length() > 100 ? 
                inputData.substring(0, 97) + "..." : 
                inputData;
            sb.append(" [inputData=").append(dataPreview).append("]");
        }
        
        return sb.toString();
    }
    
    // TODO: Add methods to extract specific details from the input data for better diagnostics
    // FIXME: Consider adding validation for processing step names to ensure consistency
}