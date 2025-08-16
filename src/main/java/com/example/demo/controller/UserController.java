package com.example.demo.controller;

import com.example.demo.dto.request.UserRequest;
import com.example.demo.dto.request.UserUpdateRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.UserEntity;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
// Kết hợp của @Controller: đánh dấu class là spring MVC controller . Và @ResponseBody:Trả dữ liệu trực tiếp vào body của HTTP response
// Dùng để đánh dấu 1 class là RESTful API , nó xử lý các HTTP request và trả về dữ liệu JSON hoặc XML

// Vị trí trong kiến trúc spring boot : nhận request , gọi service

// RESTful API là một kiểu thiết kế API(application programming interface) theo nguyên tắc REST(Representational State Transfer),
// dùng để trao đổi dữ liệu giữa client và server qua giao thức HTTP
@RequestMapping("/users")
@RequiredArgsConstructor // tự động tạo constructor cho class với các field final
public class UserController {
    private final UserService userService;
    @PostMapping() //đây là một endpoit
    ApiResponse<UserEntity> createUser(@RequestBody @Valid UserRequest request){
        // @RequestBody trong Spring MVC là annotation dùng để ràng buộc dữ liệu từ body của HTTP request vào một đối tượng Java.
        ApiResponse<UserEntity> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.createUser(request));
        return apiResponse;
    }

    //@PreAuthorize("hasRole('ADMIN')") : dùng kiểm soát phân quyền ở mức method level security(phân quyền trực tiếp trên phương thức)
    // Vị trí kiểm tra: Trước khi phương thức được thực thi.
    @GetMapping
    ApiResponse<List<UserResponse>> getUsers(){

       var authentication = SecurityContextHolder.getContext().getAuthentication();

       log.info("User name : {}" , authentication.getName());
       authentication.getAuthorities().forEach(grantedAuthority -> log.info(grantedAuthority.getAuthority()));

        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsers())
                .build();
    }

   // @PostAuthorize("returnObject.username == authentication.name")
    // dùng kiểm soát phân quyền ở mức method level security(phần quyền trực tiếp trên phương thức)
    // Vị trí kiểm tra: Sau khi phương thức đã thực thi và trả về kết quả.
   @PreAuthorize("#userid == authentication.name or hasRole('ADMIN')")
    @GetMapping("/{userid}")
    public UserResponse getUser(@PathVariable String userid){
//        UserResponse userResponse = userService.getUserById(userid);
//        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
//        log.info(currentUsername);
//        if (!userResponse.getUsername().equals(currentUsername) &&
//                !SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
//                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
//            throw new AccessDeniedException("Bạn không có quyền truy cập user này!");
//        }
        return userService.getUserById(userid);
    }

    @PutMapping("/{userid}")
    UserResponse updateUser(@PathVariable String userid, @RequestBody UserUpdateRequest userUpdateRequest){
       return userService.updateUser(userid, userUpdateRequest);
    }

    @GetMapping("/myinfo")
    ApiResponse<UserResponse> getMyinfo(){
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setResult(userService.getMyInfo());
        return apiResponse;
    }

    @DeleteMapping("/{userid}")
    String deleteUser(@PathVariable String userid){
        userService.deleteUser(userid);
        return "user has been deleted";
    }
}
