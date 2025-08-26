package com.example.demo.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    // enums nơi tập trung mã lỗi và thông điệp

    // enum ( enumeration : liệt kê) : dùng để định nghĩa tập hợp  các hằng số
    // các giá trị bên trong là cố định . Không thể tạo giá trị mới ngoài các giá trị đã định nghĩa
    // chức năng chính : quản lý tập hợp giá trị giá trị cố định một cách an toan , dễ bảo trì

    UNCATEGORIZED_EXCEPTION(9999,"Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Uncategorized error", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1001, "User existed", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1002, "Username must at 3 characters", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(1003, "Password must 8 charactors", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1004, "User not existed", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATION(1005,"Unauthentication ", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1006, "you do not have permission", HttpStatus.FORBIDDEN),
    INVALID_DOB(1007,"Your age must be at least {min}", HttpStatus.BAD_REQUEST)
    ;

    ErrorCode(int code, String message, HttpStatusCode httpStatusCode){
        this.code = code;
        this.message = message;
        this.statusCode = httpStatusCode;
    }
    private int code;
    private String message;
    private HttpStatusCode statusCode;
}
