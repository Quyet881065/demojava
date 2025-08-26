package com.example.demo.controller;

import com.example.demo.dto.request.RoleRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.RoleResponse;
import com.example.demo.entity.RoleEntity;
import com.example.demo.mapper.RoleMapper;
import com.example.demo.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/role")
public class RoleController {
    @Autowired
    private RoleService roleService;
    @Autowired
    private RoleMapper roleMapper;

    @PostMapping
    ApiResponse<RoleResponse> create( @RequestBody RoleRequest request){
         // @RequestBody giúp phân tích cú pháp JSON body vào DTO
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<RoleResponse>> getAll(){
        List<RoleResponse> roles = roleService.getAll();
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setResult(roles);
        return apiResponse;
    }

    @DeleteMapping("/{rolename}")
    ApiResponse<Void> delete(@PathVariable Long rolename){
        roleService.delete(rolename);
        return ApiResponse.<Void>builder().build();
    }
}
