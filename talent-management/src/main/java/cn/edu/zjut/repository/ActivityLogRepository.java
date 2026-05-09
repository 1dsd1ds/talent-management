package cn.edu.zjut.repository;

import cn.edu.zjut.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    // 根据用户ID查找活动
    Page<ActivityLog> findByUserId(Long userId, Pageable pageable);

    // 根据公司名称查找活动
    @Query("SELECT a FROM ActivityLog a WHERE a.companyName = :companyName")
    Page<ActivityLog> findByCompanyName(@Param("companyName") String companyName, Pageable pageable);

    // 根据部门和公司名称查找活动
    @Query("SELECT a FROM ActivityLog a WHERE a.companyName = :companyName AND a.department = :department")
    Page<ActivityLog> findByDepartment(@Param("companyName") String companyName,
                                       @Param("department") String department,
                                       Pageable pageable);
}