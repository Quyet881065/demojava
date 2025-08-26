package com.example.demo.mapper;

import com.example.demo.dto.request.PermissionRequest;
import com.example.demo.dto.response.PermissionResponse;
import com.example.demo.entity.PermissionEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
// Mapstruct giúp tự động sinh ra code mapping giữ các đối tượng mà không cần viết thủ công
// Mapper : đánh dấu là một mapper interface , mapstruct sẽ tự động tạo ra class implements interface với code mapper giữa các đối tượng
// componentModel = "spring" : mapper này sẽ được quản lý bởi spring IoC container như 1 spring bean
public interface PermissionMapper {
    PermissionEntity toPermission(PermissionRequest request);  // DTO -> entity
    PermissionResponse toPermissionResponse(PermissionEntity permissionEntity); // entity -> DTO
}
