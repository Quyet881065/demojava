package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@Data
@Entity //Đánh dấu một class là thực thể entity để ánh xạ một bảng trong csdl
@Table(name = "users")
@AllArgsConstructor // tự động tạo constructor với tham số tương ứng với tất cả các fields trong class
@NoArgsConstructor // tạo constructor không tham số
@Builder // tu dong tao builder patter, giup tao doi tuong ngan gon
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String username;
    private String password;
    private String lastname;
    private String firstname;
    private LocalDate dob;
    @OneToMany(mappedBy = "userEntity")
    private Set<UserRoleEntity> roles;
}
