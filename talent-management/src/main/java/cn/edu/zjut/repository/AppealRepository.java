package cn.edu.zjut.repository;

import cn.edu.zjut.bean.AppealStatus;
import cn.edu.zjut.entity.Appeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppealRepository extends JpaRepository<Appeal, Integer> {

    // 根据员工用户ID统计申诉数量
    @Query("SELECT COUNT(a) FROM Appeal a WHERE a.employeeUser.id = :userId")
    Long countByEmployeeUserId(@Param("userId") Long userId);

    // 根据申诉状态统计数量
    Long countByAppealStatus(AppealStatus status);

    // 根据申诉状态和公司名称统计数量
    @Query("SELECT COUNT(a) FROM Appeal a WHERE a.appealStatus = :status AND a.workEvaluation.employeeProfile.companyName = :companyName")
    Long countByAppealStatusAndCompanyName(@Param("status") AppealStatus status,
                                           @Param("companyName") String companyName);

    // 根据员工用户ID和申诉状态查找申诉
    List<Appeal> findByEmployeeUserIdAndAppealStatus(Long employeeUserId, AppealStatus status);

    // 根据申诉状态查找申诉
    List<Appeal> findByAppealStatus(AppealStatus status);

    //根据工作评价ID和申诉状态查找申诉
    List<Appeal> findByWorkEvaluationIdAndAppealStatus(Integer workEvaluationId, AppealStatus status);

    //根据员工用户ID查找申诉
    @Query("SELECT a FROM Appeal a WHERE a.employeeUser.id = :userId ORDER BY a.appealedAt DESC")
    List<Appeal> findByEmployeeUserId(@Param("userId") Long userId);

    //根据工作评价ID查找申诉
    List<Appeal> findByWorkEvaluationId(Integer workEvaluationId);

    //根据员工用户ID和申诉状态统计数量
    Long countByEmployeeUserIdAndAppealStatus(Long employeeUserId, AppealStatus status);

    //根据工作评价ID统计申诉数量
    Long countByWorkEvaluationId(Integer workEvaluationId);

    //根据工作评价ID和申诉状态统计数量
    Long countByWorkEvaluationIdAndAppealStatus(Integer workEvaluationId, AppealStatus status);
    /**
     * 根据公司名和状态查找申诉
     */
    @Query("SELECT a FROM Appeal a JOIN a.employeeUser u WHERE u.companyName = :companyName AND a.appealStatus = :status")
    List<Appeal> findByCompanyNameAndAppealStatus(@Param("companyName") String companyName, @Param("status") AppealStatus status);

    /**
     * 根据公司名查找所有申诉
     */
    @Query("SELECT a FROM Appeal a WHERE a.workEvaluation.employeeProfile.companyName = :companyName")
    List<Appeal> findByCompanyName(@Param("companyName") String companyName);

    /**
     * 统计公司申诉数量
     */
    @Query("SELECT COUNT(a) FROM Appeal a WHERE a.workEvaluation.employeeProfile.companyName = :companyName")
    Long countByCompanyName(@Param("companyName") String companyName);

    /**
     * 统计公司特定状态申诉数量
     */
    @Query("SELECT COUNT(a) FROM Appeal a WHERE a.workEvaluation.employeeProfile.companyName = :companyName AND a.appealStatus = :status")
    Long countByCompanyNameAndAppealStatus(@Param("companyName") String companyName, @Param("status") AppealStatus status);
}