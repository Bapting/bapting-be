package com.bapting.domain.restaurant.entity;

import com.bapting.common.config.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "restaurants")
public class Restaurant extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RestaurantCategory category;

    @Column(nullable = false, length = 255)
    private String address;

    protected Restaurant() {
    }

    public Restaurant(String name, RestaurantCategory category, String address) {
        this.name = name;
        this.category = category;
        this.address = address;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public RestaurantCategory getCategory() {
        return category;
    }

    public String getAddress() {
        return address;
    }
}
