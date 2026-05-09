package com.bapting.domain.matching.dto;

import com.bapting.domain.matching.entity.MatchMode;
import com.bapting.domain.restaurant.entity.RestaurantCategory;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CreateMatchRequest(
        @NotNull MatchMode mode,
        @NotNull @Future LocalDateTime desiredAt,
        RestaurantCategory category,
        Long restaurantId
) {
}
