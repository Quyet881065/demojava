package com.example.demo.repository;

import com.example.demo.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository // đánh dấu class là một tầng truy xuất dữ liệu DAO(data access object), giao tiếp với database
public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {
    List<PermissionEntity> findByNameIn(List<String> names);

}
