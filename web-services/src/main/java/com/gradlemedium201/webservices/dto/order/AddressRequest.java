package com.gradlemedium201.webservices.dto.order;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * Data Transfer Object for address information used in order processing.
 * Contains validated address details for shipping and billing purposes.
 */
public class AddressRequest {

    @NotBlank(message = "Street address is required")
    @Size(max = 100, message = "Street address cannot exceed 100 characters")
    private String streetAddress;

    @Size(max = 100, message = "Street address line 2 cannot exceed 100 characters")
    private String streetAddressLine2;

    @NotBlank(message = "City is required")
    @Size(max = 50, message = "City name cannot exceed 50 characters")
    private String city;

    @NotBlank(message = "State/Province is required")
    @Size(max = 50, message = "State/Province cannot exceed 50 characters")
    private String stateProvince;

    @NotBlank(message = "Postal code is required")
    @Pattern(regexp = "^[0-9a-zA-Z-\\s]{5,10}$", message = "Invalid postal code format")
    private String postalCode;

    @NotBlank(message = "Country is required")
    @Size(max = 50, message = "Country name cannot exceed 50 characters")
    private String country;

    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number should contain 10-15 digits")
    private String phoneNumber;

    /**
     * Default constructor
     */
    public AddressRequest() {
    }

    /**
     * Full constructor for AddressRequest
     */
    public AddressRequest(String streetAddress, String streetAddressLine2, String city,
                         String stateProvince, String postalCode, String country, 
                         String phoneNumber) {
        this.streetAddress = streetAddress;
        this.streetAddressLine2 = streetAddressLine2;
        this.city = city;
        this.stateProvince = stateProvince;
        this.postalCode = postalCode;
        this.country = country;
        this.phoneNumber = phoneNumber;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public String getStreetAddressLine2() {
        return streetAddressLine2;
    }

    public void setStreetAddressLine2(String streetAddressLine2) {
        this.streetAddressLine2 = streetAddressLine2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "AddressRequest{" +
                "streetAddress='" + streetAddress + '\'' +
                ", streetAddressLine2='" + streetAddressLine2 + '\'' +
                ", city='" + city + '\'' +
                ", stateProvince='" + stateProvince + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", country='" + country + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}