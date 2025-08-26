package com.example.demo.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest {
     private String password;
     private String lastname;
     private String firstname;
     private LocalDate dob;
     private List<String> roles;
}
