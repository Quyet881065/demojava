package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "role_permissions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RolePermissionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Role
    @ManyToOne
    @JoinColumn(name = "role_name" )
    private RoleEntity role;

    // Permission
    @ManyToOne
    @JoinColumn(name = "permission")
    private PermissionEntity permission;
}
