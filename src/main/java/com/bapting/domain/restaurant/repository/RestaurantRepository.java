package com.bapting.domain.restaurant.repository;

import com.bapting.domain.restaurant.entity.Restaurant;
import com.bapting.domain.restaurant.entity.RestaurantCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    @Query("""
            SELECT r
            FROM Restaurant r
            WHERE (:category IS NULL OR r.category = :category)
              AND (:keyword IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Restaurant> search(
            @Param("category") RestaurantCategory category,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
