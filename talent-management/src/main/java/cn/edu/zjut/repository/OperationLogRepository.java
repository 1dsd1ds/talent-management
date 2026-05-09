package cn.edu.zjut.repository;

import cn.edu.zjut.bean.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Integer> {
    @Query("SELECT ol FROM OperationLog ol WHERE ol.user.id = :userId")
    Page<OperationLog> findByUserId(@Param("userId") Long userId, Pageable pageable);

    // 根据公司名称查找操作日志
    @Query("SELECT ol FROM OperationLog ol WHERE ol.companyName = :companyName")
    Page<OperationLog> findByCompanyName(@Param("companyName") String companyName, Pageable pageable);

    /**
     * 根据操作类型查找操作日志
     */
    List<OperationLog> findByOperationType(String operationType);

    @Query("SELECT ol FROM OperationLog ol WHERE ol.companyName = :companyName AND ol.user.department = :department")
    Page<OperationLog> findByCompanyNameAndDepartment(
            @Param("companyName") String companyName,
            @Param("department") String department,
            Pageable pageable);

    /**
     * 根据时间范围查找操作日志
     */
    List<OperationLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 根据目标表和目标ID查找操作日志
     */
    List<OperationLog> findByTargetTableAndTargetId(String targetTable, Integer targetId);

    /**
     * 统计用户的操作次数
     */
    Long countByUser_Id(Long userId);

    /**
     * 获取公司最近的操作日志
     */
    @Query("SELECT ol FROM OperationLog ol WHERE ol.companyName = :companyName ORDER BY ol.createdAt DESC")
    List<OperationLog> findRecentByCompanyName(@Param("companyName") String companyName, org.springframework.data.domain.Pageable pageable);
}