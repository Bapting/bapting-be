package com.bapting.domain.restaurant.controller;

import com.bapting.common.web.ApiResponse;
import com.bapting.common.web.PageResponse;
import com.bapting.domain.restaurant.dto.RestaurantSummaryResponse;
import com.bapting.domain.restaurant.entity.RestaurantCategory;
import com.bapting.domain.restaurant.service.RestaurantService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ApiResponse<PageResponse<RestaurantSummaryResponse>> getRestaurants(
            @RequestParam(required = false) RestaurantCategory category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(restaurantService.getRestaurants(category, keyword, page, size));
    }
}
