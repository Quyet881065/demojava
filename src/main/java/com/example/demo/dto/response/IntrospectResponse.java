package com.example.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder // Giúp tự động tạo builder patter cho class
@AllArgsConstructor //lombok sẽ tự động tạo constructor với tất cả tham số tương ứng với tất cả các fields trong class
@NoArgsConstructor // tạo constructor không tham số (defalult constructor)
public class IntrospectResponse {
    private boolean valid;
}
