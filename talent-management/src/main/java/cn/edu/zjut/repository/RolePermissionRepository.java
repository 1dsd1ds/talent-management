package cn.edu.zjut.repository;

import cn.edu.zjut.entity.Permission;
import cn.edu.zjut.entity.RolePermission;
import cn.edu.zjut.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, Integer> {
    List<RolePermission> findByRole(UserRole role);
    boolean existsByRoleAndPermission(UserRole role, Permission permission);
}
