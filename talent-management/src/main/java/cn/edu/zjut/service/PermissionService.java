package cn.edu.zjut.service;

import cn.edu.zjut.constants.PermissionConstants;
import cn.edu.zjut.entity.Permission;
import cn.edu.zjut.entity.RolePermission;
import cn.edu.zjut.entity.User;
import cn.edu.zjut.enums.UserRole;
import cn.edu.zjut.repository.PermissionRepository;
import cn.edu.zjut.repository.RolePermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    /**
     * 初始化权限数据
     */
    public void initializePermissions() {
        // 创建权限定义
        Map<String, String> permissionDefinitions = new HashMap<>();
        permissionDefinitions.put(PermissionConstants.EMPLOYEE_PROFILE_CREATE, "创建员工档案");
        permissionDefinitions.put(PermissionConstants.EMPLOYEE_PROFILE_UPDATE, "修改员工档案");
        permissionDefinitions.put(PermissionConstants.EMPLOYEE_PROFILE_VIEW, "查看员工档案");
        permissionDefinitions.put(PermissionConstants.EMPLOYEE_PROFILE_DELETE, "删除员工档案");
        permissionDefinitions.put(PermissionConstants.EMPLOYEE_PROFILE_VIEW_WITH_ACCESS_CODE, "通过访问码查看档案");
        permissionDefinitions.put(PermissionConstants.EVALUATION_CREATE, "创建工作评价");
        permissionDefinitions.put(PermissionConstants.EVALUATION_VIEW, "查看工作评价");
        permissionDefinitions.put(PermissionConstants.EVALUATION_UPDATE, "修改工作评价");
        permissionDefinitions.put(PermissionConstants.EVALUATION_DELETE, "删除工作评价");
        permissionDefinitions.put(PermissionConstants.APPEAL_CREATE, "提交申诉");
        permissionDefinitions.put(PermissionConstants.APPEAL_REVIEW, "审核申诉");
        permissionDefinitions.put(PermissionConstants.CROSS_ORGANIZATION_ACCESS_REQUEST, "请求跨组织访问");
        permissionDefinitions.put(PermissionConstants.CROSS_ORGANIZATION_ACCESS_APPROVE, "审批跨组织访问");

        for (Map.Entry<String, String> entry : permissionDefinitions.entrySet()) {
            if (!permissionRepository.existsByCode(entry.getKey())) {
                Permission permission = new Permission();
                permission.setName(entry.getValue());
                permission.setCode(entry.getKey());
                permission.setDescription(entry.getValue());
                permissionRepository.save(permission);
            }
        }

        // 分配角色权限
        assignRolePermissions();
    }

    /**
     * 分配角色权限
     */
    private void assignRolePermissions() {
        // HR权限
        assignPermissionsToRole(UserRole.HR, Arrays.asList(
                PermissionConstants.EMPLOYEE_PROFILE_CREATE,
                PermissionConstants.EMPLOYEE_PROFILE_UPDATE,
                PermissionConstants.EMPLOYEE_PROFILE_VIEW,
                PermissionConstants.EVALUATION_CREATE,
                PermissionConstants.EVALUATION_VIEW,
                PermissionConstants.EVALUATION_UPDATE,
                PermissionConstants.EVALUATION_DELETE,
                PermissionConstants.CROSS_ORGANIZATION_ACCESS_APPROVE,
                PermissionConstants.CROSS_ORGANIZATION_ACCESS_REQUEST,
                PermissionConstants.EMPLOYEE_PROFILE_VIEW_WITH_ACCESS_CODE,
                PermissionConstants.APPEAL_REVIEW
        ));

        // 部门经理权限
        assignPermissionsToRole(UserRole.DEPARTMENT_MANAGER, Arrays.asList(
                PermissionConstants.EMPLOYEE_PROFILE_VIEW,
                PermissionConstants.EVALUATION_CREATE,
                PermissionConstants.EVALUATION_VIEW,
                PermissionConstants.EVALUATION_UPDATE,
                PermissionConstants.EVALUATION_DELETE
        ));

        // 员工权限
        assignPermissionsToRole(UserRole.EMPLOYEE, Arrays.asList(
                PermissionConstants.APPEAL_CREATE,
                PermissionConstants.EMPLOYEE_PROFILE_VIEW  // 员工可以查看自己的档案
        ));

        // 管理员权限
        assignPermissionsToRole(UserRole.ADMIN, Arrays.asList(
                PermissionConstants.EMPLOYEE_PROFILE_DELETE,
                PermissionConstants.APPEAL_REVIEW,

                PermissionConstants.EMPLOYEE_PROFILE_VIEW_WITH_ACCESS_CODE
        ));
    }

    private void assignPermissionsToRole(UserRole role, List<String> permissionCodes) {
        for (String permissionCode : permissionCodes) {
            Permission permission = permissionRepository.findByCode(permissionCode);
            if (permission != null && !rolePermissionRepository.existsByRoleAndPermission(role, permission)) {
                RolePermission rolePermission = new RolePermission();
                rolePermission.setRole(role);
                rolePermission.setPermission(permission);
                rolePermissionRepository.save(rolePermission);
            }
        }
    }

    /**
     * 检查用户是否有特定权限
     */
    public boolean hasPermission(User user, String permissionCode) {
        try {
            UserRole userRole = UserRole.fromCode(user.getRole());

            // 特殊权限处理：员工查看自己档案
            if (PermissionConstants.EMPLOYEE_PROFILE_VIEW.equals(permissionCode)) {
                // 员工只能查看自己的档案（通过其他逻辑处理）
                return userRole == UserRole.EMPLOYEE ||
                        hasRolePermission(userRole, permissionCode);
            }

            return hasRolePermission(userRole, permissionCode);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasRolePermission(UserRole role, String permissionCode) {
        Permission permission = permissionRepository.findByCode(permissionCode);
        if (permission == null) return false;

        return rolePermissionRepository.existsByRoleAndPermission(role, permission);
    }

    /**
     * 获取用户的所有权限
     */
    public Set<String> getUserPermissions(User user) {
        try {
            UserRole userRole = UserRole.fromCode(user.getRole());
            List<RolePermission> rolePermissions = rolePermissionRepository.findByRole(userRole);

            return rolePermissions.stream()
                    .map(rp -> rp.getPermission().getCode())
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            return Collections.emptySet();
        }
    }

    /**
     * 检查用户是否有通过访问码查看档案的权限
     */
    public boolean canViewWithAccessCode(User user) {
        return hasPermission(user, PermissionConstants.EMPLOYEE_PROFILE_VIEW_WITH_ACCESS_CODE) ||
                hasPermission(user, PermissionConstants.EMPLOYEE_PROFILE_VIEW);
    }
}