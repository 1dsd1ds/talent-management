package cn.edu.zjut.service;

import cn.edu.zjut.enums.UserRole;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class RoleService {

    /**
     * 获取所有可用角色
     */
    public List<UserRole> getAllRoles() {
        return Arrays.asList(UserRole.values());
    }

    /**
     * 获取所有角色代码
     */
    public List<String> getAllRoleCodes() {
        return Arrays.asList("admin", "hr", "department_manager", "employee");
    }

    /**
     * 获取角色显示名称
     */
    public String getRoleDisplayName(String roleCode) {
        try {
            UserRole role = UserRole.fromCode(roleCode);
            return role.getName();
        } catch (Exception e) {
            return roleCode;
        }
    }

    /**
     * 验证角色代码是否有效
     */
    public boolean isValidRole(String roleCode) {
        try {
            UserRole.fromCode(roleCode);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查角色是否有特定权限
     */
    public boolean hasPermission(String roleCode, String permission) {
        try {
            UserRole role = UserRole.fromCode(roleCode);

            // 简单的权限检查逻辑
            switch (permission) {
                case "manage_users":
                    return role == UserRole.ADMIN;
                case "manage_profiles":
                    return role == UserRole.ADMIN || role == UserRole.HR;
                case "view_profiles":
                    return role == UserRole.ADMIN || role == UserRole.HR || role == UserRole.DEPARTMENT_MANAGER;
                case "view_own_profile":
                    return true; // 所有角色都可以查看自己的档案
                default:
                    return false;
            }
        } catch (Exception e) {
            return false;
        }
    }
}