package com.example.demo.dto.request;

import com.example.demo.validator.DobConstraint;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@AllArgsConstructor //Chức năng : lombok sẽ tự động tạo constructor với tất cả tham số tương ứng với tất cả các fields trong class
@NoArgsConstructor // Lombok sẽ tự động tạo constructor không tham số (default constructor)
@Builder // Tự động tạo builder patter cho class , giúp tạo đối tượng ngắn gọn , dễ đọc , tránh constructor dài
public class UserRequest {
    @Size(min = 3,message = "USERNAME_INVALID")
    private String username;

    @Size(min = 8, message = "PASSWORD_INVALID")
    private String password;
    private String lastname;
    private String firstname;
    @DobConstraint(min = 17 , message = "INVALID_DOB")
    private LocalDate dob;
}
