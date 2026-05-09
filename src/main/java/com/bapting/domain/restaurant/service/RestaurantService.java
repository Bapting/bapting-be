package com.bapting.domain.restaurant.service;

import com.bapting.common.web.PageResponse;
import com.bapting.domain.restaurant.dto.RestaurantSummaryResponse;
import com.bapting.domain.restaurant.entity.Restaurant;
import com.bapting.domain.restaurant.entity.RestaurantCategory;
import com.bapting.domain.restaurant.repository.RestaurantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<RestaurantSummaryResponse> getRestaurants(
            RestaurantCategory category,
            String keyword,
            int page,
            int size
    ) {
        Page<Restaurant> result = restaurantRepository.search(category, normalize(keyword), PageRequest.of(page, size));
        return new PageResponse<>(
                result.getContent().stream().map(this::mapToResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    private RestaurantSummaryResponse mapToResponse(Restaurant restaurant) {
        return new RestaurantSummaryResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getCategory(),
                restaurant.getAddress()
        );
    }

    private String normalize(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }
}
