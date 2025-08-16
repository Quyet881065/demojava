package com.example.demo.controller;

import com.example.demo.dto.request.AuthenticationRequest;
import com.example.demo.dto.request.IntrospectRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.AuthenticationResponse;
import com.example.demo.dto.response.IntrospectResponse;
import com.example.demo.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Dùng để đánh dấu 1 class là RESTful API , xử lý các HTTP request và trả về dữ liệu JSON , XML
@RequiredArgsConstructor // tự động tạo constructor cho class với các filed final
@RestController
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    ApiResponse<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest authenticationRequest){
        var result = authenticationService.authenticate(authenticationRequest);
        // var : không phải kiểu dữ liệu , dùng để suy luận kiểu dữ liệu của biến dự trên giá trị gán ban đầu . Ví dụ :
       // AuthenticationResponse result = authenticationService.authenticate(authenticationRequest);

        ApiResponse<AuthenticationResponse> response = new ApiResponse<>();
        response.setResult(result);
        return response;
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> authenticate(@RequestBody IntrospectRequest introspectRequest){
        var result = authenticationService.introspect(introspectRequest);
        // var : không phải kiểu dữ liệu , dùng để suy luận kiểu dữ liệu của biến dự trên giá trị gán ban đầu . Ví dụ :
        // AuthenticationResponse result = authenticationService.authenticate(authenticationRequest);

        ApiResponse<IntrospectResponse> response = new ApiResponse<>();
        response.setResult(result);
        return response;
    }
}
