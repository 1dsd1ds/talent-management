package cn.edu.zjut.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 用户角色枚举（简化版）
 */
public enum UserRole {
    ADMIN("admin", "系统管理员"),
    HR("hr", "企业HR"),
    DEPARTMENT_MANAGER("department_manager", "部门主管"),
    EMPLOYEE("employee", "员工");

    private final String code;
    private final String name;

    UserRole(String code, String name) {
        this.code = code;
        this.name = name;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static UserRole fromCode(String code) {
        if (code == null) {
            return EMPLOYEE; // 默认角色
        }

        for (UserRole role : values()) {
            if (role.code.equalsIgnoreCase(code)) {
                return role;
            }
        }

        // 如果找不到对应的枚举，返回默认角色
        return EMPLOYEE;
    }

    /**
     * 获取角色的 Spring Security 权限字符串
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }

    /**
     * 检查角色是否有 HR 或更高权限
     */
    public boolean isHrOrHigher() {
        return this == HR || this == ADMIN;
    }

    /**
     * 检查角色是否有部门主管或更高权限
     */
    public boolean isDepartmentManagerOrHigher() {
        return this == DEPARTMENT_MANAGER || this == HR || this == ADMIN;
    }
}