package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity //Đánh dấu một class là thực thể entity để ánh xạ một bảng trong csdl
@Table(name = "roles")
@AllArgsConstructor // tự động tạo constructor với tham số tương ứng với tất cả các fields trong class
@NoArgsConstructor // tạo constructor không tham số
 // tu dong tao builder patter, giup tao doi tuong ngan gon
public class RoleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
     private List<PermissionEntity> permissions;

}
