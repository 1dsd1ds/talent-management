package cn.edu.zjut.repository;

import cn.edu.zjut.entity.Permission;
import cn.edu.zjut.entity.RolePermission;
import cn.edu.zjut.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Integer> {
    Permission findByCode(String code);
    boolean existsByCode(String code);
}

