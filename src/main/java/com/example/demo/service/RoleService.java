package com.example.demo.service;

import com.example.demo.dto.request.RoleRequest;
import com.example.demo.dto.response.PermissionResponse;
import com.example.demo.dto.response.RoleResponse;
import com.example.demo.entity.RoleEntity;
import com.example.demo.mapper.RoleMapper;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service

public class RoleService {
    @Autowired
    RoleRepository roleRepository;
    @Autowired
    PermissionRepository permissionRepository;
    @Autowired
    RoleMapper roleMapper;

    // Dung mapstruct
//    public RoleResponse create(RoleRequest request) {
//        // Map DTO -> Entity (permissions bỏ qua)
//        var role = roleMapper.toRole(request);
//        // Lấy permissions từ DB
//        var permissions = permissionRepository.findByNameIn(request.getPermissions());
//        role.setPermissions(permissions);
//        // Lưu role
//        role = roleRepository.save(role);
//        // Map Entity -> Response (bao gồm cả permissions)
//        return roleMapper.toRoleResponse(role);
//    }

    public RoleResponse create(RoleRequest request) {
        // 1. DTO -> Entity
        RoleEntity role = new RoleEntity();
        role.setName(request.getName());
        role.setDescription(request.getDescription());

        // 2. Gán Permissions từ DB
        var permissions = permissionRepository.findByNameIn(request.getPermissions());
        role.setPermissions(permissions);

        // 3. Lưu role
        role = roleRepository.save(role);

        // 4. Entity -> DTO
        RoleResponse response = new RoleResponse();
        //response.setId(role.getId());
        response.setName(role.getName());
        response.setDescription(role.getDescription());

        if (role.getPermissions() != null) {
            response.setPermissionResponses(
                    role.getPermissions().stream()
                            .map(p -> {
                                PermissionResponse pr = new PermissionResponse();
                                //pr.setId(p.getId());
                                pr.setName(p.getName());
                                pr.setDescription(p.getDescription());
                                return pr;
                            })
                            .toList()
            );
        }

        return response;
    }


    public List<RoleResponse> getAll(){
         return roleRepository.findAll().stream()
                               .map(roleEntity -> roleMapper.toRoleResponse(roleEntity)).toList();
     }

     public void delete(Long roleId){
         roleRepository.deleteById(roleId);
     }

}
