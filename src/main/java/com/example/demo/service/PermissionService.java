package com.example.demo.service;

import com.example.demo.dto.request.PermissionRequest;
import com.example.demo.dto.response.PermissionResponse;
import com.example.demo.entity.PermissionEntity;
import com.example.demo.mapper.PermissionMapper;
import com.example.demo.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service // đánh dấu class là tầng xử lý nghiệp vụ , logic , tính toán , gọi repository để lấy dữ liệu để xử lý trước khi trả ra controller
public class PermissionService {
    @Autowired
    private  PermissionRepository permissionRepository;
    @Autowired
    private PermissionMapper permissionMapper;

     public PermissionResponse create(PermissionRequest request){
        PermissionEntity permissionEntity = permissionMapper.toPermission(request);
        permissionEntity = permissionRepository.save(permissionEntity);

        return permissionMapper.toPermissionResponse(permissionEntity);
    }
    public List<PermissionResponse> getAll(){
         List<PermissionEntity> permissions = permissionRepository.findAll();
         return permissions.stream().map(permissionEntity -> permissionMapper.toPermissionResponse(permissionEntity)).toList();
    }
    public void delete(Long permission){
         permissionRepository.deleteById(permission);
    }
}
