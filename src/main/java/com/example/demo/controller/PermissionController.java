package com.example.demo.controller;

import com.example.demo.dto.request.PermissionRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.PermissionResponse;
import com.example.demo.entity.PermissionEntity;
import com.example.demo.service.PermissionService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // đánh dấu class là 1 RESTful API , xử lý các Http request , và về dữ liệu JSON , XML
@RequestMapping("/permission")
@RequiredArgsConstructor // tu dong tao construct cho cac field final
public class PermissionController {
    @Autowired
     private PermissionService permissionService;

    @PostMapping
    ApiResponse<PermissionResponse> create(@RequestBody PermissionRequest request){
        // @RequestBody ràng bộc dữ liệu body của Http request vào 1 đối tượng java
        PermissionResponse permissionResponse = permissionService.create(request);
        return  ApiResponse.<PermissionResponse>builder()
                .result(permissionResponse)
                .build();
    }

    @GetMapping
    ApiResponse<List<PermissionResponse>> getAll(){
        List<PermissionResponse> permissionResponse = permissionService.getAll();
        return ApiResponse.<List<PermissionResponse>>builder()
                .result(permissionResponse)
                .build();
    }
    @DeleteMapping("/{permission}")
    ApiResponse<Void> delete(@PathVariable Long permission){
        permissionService.delete(permission);
        return ApiResponse.<Void>builder().build();
    }
}
