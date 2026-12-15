package com.stayora.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyResponse {
    private long propertyId;
    private String address;
    private String city;
    private long hostId;
    private String hostName;
    private double price;
    private String propertyName;
    private String country;
    private String description;
    private int availability;
    private int guestsAllowed;
    private int bedsAllowed;
    private int bathrooms;
    private List<String> additionalFacilities;
    private Double averageRating;
    private List<String> imageUrls;
}
