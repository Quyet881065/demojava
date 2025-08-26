package com.example.demo.dto.request;

import lombok.Data;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;
import java.util.Set;

@Data
public class RoleRequest {
    private String name;
    private String description;
     private List<String> permissions;
}
