package com.example.demo.controller;

import com.example.demo.dto.request.AuthenticationRequest;
import com.example.demo.dto.request.IntrospectRequest;
import com.example.demo.dto.request.LogoutRequest;
import com.example.demo.dto.request.RefreshRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.AuthenticationResponse;
import com.example.demo.dto.response.IntrospectResponse;
import com.example.demo.service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

// Dùng để đánh dấu 1 class là RESTful API , xử lý các HTTP request và trả về dữ liệu JSON , XML
@RequiredArgsConstructor // tự động tạo constructor cho class với các filed final
@RestController
@RequestMapping("/auth")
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
    ApiResponse<IntrospectResponse> authenticate(@RequestBody IntrospectRequest introspectRequest) throws ParseException, JOSEException {
        var result = authenticationService.introspect(introspectRequest);
        // var : không phải kiểu dữ liệu , dùng để suy luận kiểu dữ liệu của biến dự trên giá trị gán ban đầu . Ví dụ :
        // AuthenticationResponse result = authenticationService.authenticate(authenticationRequest);

        ApiResponse<IntrospectResponse> response = new ApiResponse<>();
        response.setResult(result);
        return response;
    }

    @PostMapping("/logout")
    ApiResponse<Void> logout(@RequestBody LogoutRequest request) throws ParseException, JOSEException {
         authenticationService.logout(request);
         return ApiResponse.<Void>builder()
                .build();
    }

    @PostMapping("/refresh")
    AuthenticationResponse refreshToken(@RequestBody RefreshRequest request) throws ParseException, JOSEException {
        return authenticationService.refreshToken(request);
    }
}
