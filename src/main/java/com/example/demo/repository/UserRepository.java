package com.example.demo.repository;

import com.example.demo.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository  // Có chức năng đánh dấu một class là tầng truy xuất dữ liệu(DAO - Data Access Object) , giao tiếp với database
public interface UserRepository extends JpaRepository<UserEntity, String> {
        boolean existsByUsername(String username);
        Optional<UserEntity> findByUsername(String username);
        // Optional : giúp xử lý giá trị null an toàn hơn
}
