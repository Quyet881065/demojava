package com.example.demo.mapper;
import com.example.demo.dto.request.UserRequest;
import com.example.demo.dto.request.UserUpdateRequest;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring" ,uses = RoleMapper.class)
// mapstruct : giúp tự động sinh code mapping giữa các object mà không cần viết thủ công
// Mapper : đánh dấu đây là 1 mapper interface , mapstruct sẽ tự động tạo tạo ra class implement interface với code mapper giữa các object
// componentModel = "spring" : Nói với MapStruct rằng mapper này sẽ được quản lý bởi Spring IoC Container như một Spring Bean.
public interface UserMapper {
    UserEntity toUser(UserRequest request); // DTO -> entity
   // @Mapping(target = "roles", ignore = true)
    UserResponse toUserResponse(UserEntity userEntity);  // entity -> DTO

    @Mapping(target = "roles" , ignore = true)
    void updateUser(@MappingTarget UserEntity userEntity, UserUpdateRequest userUpdateRequest);
    // userUpdateRequest -> userEntity
    // Annotation @MappingTarget báo cho MapStruct biết không tạo object mới,
    // mà cập nhật trực tiếp object userEntity đã truyền vào.

}
