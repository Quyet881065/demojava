package com.example.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder // Giúp tự động tạo builder patter cho class
@AllArgsConstructor //lombok sẽ tự động tạo constructor với tất cả tham số tương ứng với tất cả các fields trong class
public class AuthenticationResponse {
    private String token;
    private boolean authentication;
}
