package com.example.demo.exception;
// AppException là custom exception (ngoại lệ tùy chỉnh) kế thừa từ RuntimeException.
//  super(errorCode.getMessage()) : Gọi constructor của RuntimeException để set thông điệp lỗi (message) cho exception.
// Giúp bạn vẫn dùng được getMessage() như exception bình thường.

public class AppException extends RuntimeException{
   public AppException(ErrorCode errorCode){
       super(errorCode.getMessage());
       this.errorCode = errorCode;
   }
   private ErrorCode errorCode;

   public ErrorCode getErrorCode(){
       return errorCode;
   }

   public void setErrorCode(ErrorCode errorCode){
       this.errorCode = errorCode;
   }
}
