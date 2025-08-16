package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Entity //Đánh dấu một class là thực thể entity để ánh xạ một bảng trong csdl
@Table(name = "roles")
@AllArgsConstructor // tự động tạo constructor với tham số tương ứng với tất cả các fields trong class
@NoArgsConstructor // tạo constructor không tham số
 // tu dong tao builder patter, giup tao doi tuong ngan gon
public class RoleEntity {
    @Id
    private String name;
    private String description;

    // Quan hệ OneToMany tới bảng trung gian
    @OneToMany(mappedBy = "role")
    private Set<RolePermissionEntity> rolePermissions;

    @OneToMany(mappedBy = "role")
    private Set<UserRoleEntity> userRoles;
}
