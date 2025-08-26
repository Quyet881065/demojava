package com.example.demo.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResponse {
    // Thêm constructor nhận name và description
    public PermissionResponse(String name, String description) {
        this.name = name;
        this.description = description;
    }
    private Long id;
    private String name;
    private String description;
}
