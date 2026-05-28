package com.bapting.domain.user.repository;

import com.bapting.domain.user.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByStudentId(String studentId);

    boolean existsByStudentId(String studentId);
}
