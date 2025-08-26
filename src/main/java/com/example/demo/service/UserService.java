package com.example.demo.service;

import com.example.demo.dto.request.UserRequest;
import com.example.demo.dto.request.UserUpdateRequest;
import com.example.demo.dto.response.PermissionResponse;
import com.example.demo.dto.response.RoleResponse;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.RoleEntity;
import com.example.demo.entity.UserEntity;
import com.example.demo.enums.Role;
import com.example.demo.exception.AppException;
import com.example.demo.exception.ErrorCode;
import com.example.demo.mapper.UserMapper;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
// chứa xử lý nghiệp vụ , gọi @Repository để lấy dữ liệu xử lý kết quả trước khi trả ra controller

// Spring nhận diện class này là một Spring Bean (thông qua Component Scanning) và đưa vào IoC Container để quản lý.
// IoC Container (inversion of control container) : là một phần cốt lõi trong spring , dùng để quản lý vòng đời và
// sự phụ thuộc của các đối tượng

// Component scanning(quét thành phần) : là cho phép spring quét các package để tìm class có annotation(@Componse, @Repositoty, @Service...)
// và tự động chuyển chúng thành spring bean để quản lý

// Ioc(inversion of control) nghĩa là đảo ngược quyền điều kiển : thay vì bạn tạo và quản lý đối tượng , Ioc sẽ làm việc đó
// Container : là nơi lưu trữ, tạo, cung cấp tiêm(inject) đối tượng khi cần

// Trong spring có hai loại Ioc container chính : BeanFactory - container cơ bản , ApplicationContext - mở rộng từ BeanFactory , nhiều tính năng hơn

// Chức năng chính của Ioc container ;
// 1. Quản lý vòng đời Bean : tạo(instantiate), khởi tạo(initialize), và huỷ(destroy) các đối tương bean khi ứng dụng chạy . Tạo
// tự động các đối tượng bean dựa vào cấu hình hoặc annotation (@Componse, @Repository, @Service ...)
// 2. Quản lý dependency ịnjection(DI) : tự động bơm(inject) các phụ thuộc vào đối tượng
public class UserService {
    @Autowired
    // dùng để tự động tiêm(inject) các denpendency vào một bean . Nó thuộc về spring denpendency injection cơ chế của Ioc container
    // khi spring thấy @Autowired nó sẽ tìm trong ApplicationContext 1 bean phù hợp với kiểu dữ liệu cần và tự động gán(inject) nó
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserResponse createUser(UserRequest request){
        if(userRepository.existsByUsername(request.getUsername()))
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        UserEntity newUser = userMapper.toUser(request); // chuyển từ DTO -> entity
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));

        Set<String> roles = new HashSet<>();
        roles.add(Role.USER.name());
//        newUser.setRoles(roles);
        return userMapper.toUserResponse(userRepository.save(newUser));
    }

    @PreAuthorize("hasRole('APPROVE_POST')")
    // @PreAuthorize : dùng để kiểm soát phần quyền ở mức methods level security(phân quyền trực tiếp trên phương thức)
    // Vị trí kiểm tra : trước khi phương thức kiểm tra
    public List<UserResponse> getUsers(){
        log.info("In method get Users");
        return userRepository.findAll().stream().map(userEntity ->
                userMapper.toUserResponse(userEntity)).toList();
    }

    public UserResponse getUserById(String userid){
        return userMapper.toUserResponse(userRepository.findById(userid).orElseThrow(()->   // entity -> DTO
               new RuntimeException("User not found")));
    }

    public UserResponse getMyInfo(){
        SecurityContext context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();
        UserEntity userEntity = userRepository.findByUsername(name).orElseThrow(() -> new AppException(ErrorCode.USER_EXISTED));
        return userMapper.toUserResponse(userEntity);   // entity -> DTO
    }

    public UserResponse updateUser(String userid, UserUpdateRequest userUpdateRequest) {
        // 1. Lấy user từ DB
        UserEntity existing = userRepository.findById(userid)
                .orElseThrow(() -> new RuntimeException("User not existed"));

        userMapper.updateUser(existing, userUpdateRequest);

        existing.setPassword(passwordEncoder.encode(userUpdateRequest.getPassword()));
        // 3. Lấy RoleEntity từ tên và gán cho user
        List<RoleEntity> roles = roleRepository.findAllByNameIn(userUpdateRequest.getRoles());
        existing.setRoles(new HashSet<>(roles));
        // 4. Lưu user
        UserEntity savedUser = userRepository.save(existing);
        // 5. Map thủ công sang DTO
        UserResponse userResponse = new UserResponse();
        //userResponse.setId(savedUser.getId());
        userResponse.setUsername(savedUser.getUsername());
        userResponse.setFirstname(savedUser.getFirstname());
        userResponse.setLastname(savedUser.getLastname());
        userResponse.setDob(savedUser.getDob());
        // Map roles
        List<RoleResponse> roleResponses = savedUser.getRoles().stream().map(roleEntity -> {
            RoleResponse roleResponse = new RoleResponse();
            roleResponse.setId(roleEntity.getId());
            roleResponse.setName(roleEntity.getName());
            roleResponse.setDescription(roleEntity.getDescription());

            // Map permissions
            List<PermissionResponse> permissionResponses = roleEntity.getPermissions().stream()
                    .map(permission -> new PermissionResponse(
                            permission.getName(),        // dùng name làm id/identifier
                            permission.getDescription()  // dùng description
                    )).collect(Collectors.toList());
            roleResponse.setPermissionResponses(permissionResponses);
            return roleResponse;
        }).collect(Collectors.toList());
        userResponse.setRoles(new HashSet<>(roleResponses));
        return userResponse;
    }


    public void deleteUser(String id){
        userRepository.deleteById(id);
    }
}
