package com.amazon.order;

public class Address {
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;

    public Address(String street, String city, String state, String zipCode, String country) {
        this.street = street;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public String getCountry() {
        return country;
    }

    /**
     * Returns a multi-line string formatted for a shipping label.
     * Example Output:
     * 123 Maple St
     * Springfield, IL 62704
     * USA
     */
    public String getFormattedAddress() {
        // We use \n to move the cursor to the next line in the console
        return street + "\n" +
                city + ", " + state + " " + zipCode + "\n" +
                country;
    }

    @Override
    public String toString() {
        return street + "\n" + city + ", " + state + " " + zipCode + "\n" + country;
    }
}