package com.gradlemedium201.commonutils.reporting;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility class for report generation and formatting.
 * Provides common methods used across different report templates.
 */
public class ReportUtils {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
    private static final DateTimeFormatter DATE_FORMATTER_SHORT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    /**
     * Generates a standard report header with title, date, and separator line
     *
     * @param title the report title
     * @param date the report date
     * @param includeSeparator whether to include a separator line
     * @return formatted report header
     */
    public String generateHeader(String title, LocalDate date, boolean includeSeparator) {
        StringBuilder header = new StringBuilder();
        header.append(title.toUpperCase()).append("\n");
        header.append("Generated on: ").append(formatDate(date)).append("\n");
        
        if (includeSeparator) {
            header.append(generateSeparatorLine(40)).append("\n");
        }
        
        return header.toString();
    }
    
    /**
     * Formats a date according to the standard report date format
     *
     * @param date the date to format
     * @return formatted date string
     */
    public String formatDate(LocalDate date) {
        if (date == null) {
            return "N/A";
        }
        return date.format(DATE_FORMATTER);
    }
    
    /**
     * Formats a date using the short date format
     *
     * @param date the date to format
     * @return formatted short date string
     */
    public String formatShortDate(LocalDate date) {
        if (date == null) {
            return "N/A";
        }
        return date.format(DATE_FORMATTER_SHORT);
    }
    
    /**
     * Generates a separator line of specified length
     *
     * @param length the length of the separator line
     * @return separator line as string
     */
    public String generateSeparatorLine(int length) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < length; i++) {
            line.append("-");
        }
        return line.toString();
    }
    
    /**
     * Formats currency values for reports
     *
     * @param amount the monetary amount
     * @return formatted currency string
     */
    public String formatCurrency(Double amount) {
        if (amount == null) {
            return "$0.00";
        }
        return String.format("$%.2f", amount);
    }
    
    /**
     * Generates a table row with columns padded to specified widths
     *
     * @param columns the column values
     * @param columnWidths the width for each column
     * @return formatted table row
     */
    public String generateTableRow(List<String> columns, List<Integer> columnWidths) {
        if (columns.size() != columnWidths.size()) {
            throw new IllegalArgumentException("Number of columns must match number of column widths");
        }
        
        StringBuilder row = new StringBuilder();
        
        for (int i = 0; i < columns.size(); i++) {
            String col = columns.get(i);
            int width = columnWidths.get(i);
            
            if (col == null) {
                col = "";
            }
            
            // Truncate if too long or pad if too short
            if (col.length() > width) {
                row.append(col.substring(0, width - 3)).append("...");
            } else {
                row.append(col);
                for (int j = col.length(); j < width; j++) {
                    row.append(" ");
                }
            }
            
            // Add spacing between columns
            if (i < columns.size() - 1) {
                row.append(" | ");
            }
        }
        
        return row.toString();
    }
    
    /**
     * Formats percentage values for reports
     *
     * @param value the decimal value to format as percentage
     * @return formatted percentage string
     */
    public String formatPercentage(Double value) {
        if (value == null) {
            return "0.00%";
        }
        return String.format("%.2f%%", value * 100);
    }
    
    /**
     * Creates a summary section with key-value pairs
     *
     * @param data map of key-value pairs for the summary
     * @param labelWidth width to use for the labels
     * @return formatted summary section
     */
    public String createSummarySection(Map<String, String> data, int labelWidth) {
        StringBuilder summary = new StringBuilder();
        
        for (Map.Entry<String, String> entry : data.entrySet()) {
            StringBuilder line = new StringBuilder(entry.getKey());
            
            // Pad label to width
            while (line.length() < labelWidth) {
                line.append(" ");
            }
            
            line.append(": ").append(entry.getValue()).append("\n");
            summary.append(line);
        }
        
        return summary.toString();
    }
    
    /**
     * Formats large numbers with thousand separators
     *
     * @param number the number to format
     * @return formatted number string with thousand separators
     */
    public String formatNumber(long number) {
        return String.format("%,d", number);
    }
    
    /**
     * Applies a transformation function to a string if not null,
     * or returns a default value if null
     *
     * @param value the input value
     * @param transformer the transformation function
     * @param defaultValue the default value to use if input is null
     * @return transformed value or default
     */
    public <T, R> R transformOrDefault(T value, Function<T, R> transformer, R defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        return transformer.apply(value);
    }
    
    /**
     * Centers text within a specified width
     *
     * @param text the text to center
     * @param width the total width
     * @return centered text
     */
    public String centerText(String text, int width) {
        if (text == null) {
            text = "";
        }
        
        if (text.length() >= width) {
            return text;
        }
        
        int padding = (width - text.length()) / 2;
        StringBuilder centeredText = new StringBuilder();
        
        for (int i = 0; i < padding; i++) {
            centeredText.append(" ");
        }
        
        centeredText.append(text);
        
        while (centeredText.length() < width) {
            centeredText.append(" ");
        }
        
        return centeredText.toString();
    }
}