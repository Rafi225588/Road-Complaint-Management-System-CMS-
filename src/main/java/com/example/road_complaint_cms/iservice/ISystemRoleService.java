
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.SystemRoleRequest;
import com.example.road_complaint_cms.dto.response.SystemRoleResponse;

import java.util.List;

public interface ISystemRoleService {

    SystemRoleResponse createRole(SystemRoleRequest request);

    List<SystemRoleResponse> getAllRoles();

    SystemRoleResponse getRoleById(Long id);

    SystemRoleResponse getRoleByName(String roleName);

    SystemRoleResponse updateRole(Long id, SystemRoleRequest request);

    SystemRoleResponse updateRoleStatus(Long id, boolean active);
}
