package com.stayora.entity;

import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Entity 
@Table(name="properties")
public class Property {

    @Id 
    @Column
    private long propertyId;

    @Column(nullable=false)
    private String address;

    @Column(nullable=false)
    private String city;

    @Column(nullable=false)
    private long hostId;

    @Column(nullable=false)
    private String hostName;

    @Column(nullable=false)
    private double price;

    @Column(nullable=false)
    private String propertyName;

    @Column 
    private String country;

    @Column(nullable=false)
    private String description;

    @Column(nullable=false, columnDefinition="integer default 0")
    private int availability = 0;

    @Column(nullable=false, columnDefinition="integer default 0")
    private int guestsAllowed;

    @Column(nullable=false, columnDefinition="integer default 0")
    private int bedsAllowed;

    @Column(nullable=false, columnDefinition="integer default 0")
    private int bathrooms;

    @ElementCollection
    @CollectionTable(name="property_facilities", joinColumns=@JoinColumn(name="property_id"))
    @OrderColumn(name="facility_order")
    @Column(name="facility", nullable=false)
    private List<String> additionalFacilities = new ArrayList<>();


}
