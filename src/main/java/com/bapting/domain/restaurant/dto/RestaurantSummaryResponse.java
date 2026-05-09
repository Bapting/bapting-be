package com.bapting.domain.restaurant.dto;

import com.bapting.domain.restaurant.entity.RestaurantCategory;

public record RestaurantSummaryResponse(
        Long id,
        String name,
        RestaurantCategory category,
        String address
) {
}
