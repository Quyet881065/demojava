package com.example.demo.mapper;

import com.example.demo.dto.request.RoleRequest;
import com.example.demo.dto.response.PermissionResponse;
import com.example.demo.dto.response.RoleResponse;
import com.example.demo.entity.PermissionEntity;
import com.example.demo.entity.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring",  uses = PermissionMapper.class)
// Mapstruct giúp tự động sinh ra code mapping giữ các đối tượng mà không cần viết thủ công
// Mapper : đánh dấu là một mapper interface , mapstruct sẽ tự động tạo ra class implements interface với code mapper giữa các đối tượng
// componentModel = "spring" : mapper này sẽ được quản lý bởi spring IoC container như 1 spring bean
public interface RoleMapper {

    // DTO -> Entity (bỏ qua rolePermissions vì sẽ set ở service)
    @Mapping(target = "permissions", ignore = true)
    RoleEntity toRole(RoleRequest request);  // DTO -> entity

    // Entity -> DTO (map RoleEntity -> RoleResponse)
    @Mapping(target = "permissionResponses", source = "permissions")
    RoleResponse toRoleResponse(RoleEntity role);

    // Map List<PermissionEntity> -> List<PermissionResponse>
    List<PermissionResponse> toPermissionResponses(List<PermissionEntity> permissions);

    // Map List<RoleEntity> -> List<RoleResponse> (tiện khi map nhiều roles)
    List<RoleResponse> toRoleResponses(List<RoleEntity> roles);
}
