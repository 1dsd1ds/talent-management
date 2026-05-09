package cn.edu.zjut.repository;

import cn.edu.zjut.bean.WorkEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkEvaluationRepository extends JpaRepository<WorkEvaluation, Integer> {

    // 根据员工档案ID查找评价
    List<WorkEvaluation> findByEmployeeProfileId(Integer employeeProfileId);

    // 统计员工档案的评价数量 - 两种方法都提供
    Long countByEmployeeProfileId(Integer employeeProfileId);

    // 添加缺失的方法：使用下划线的版本
    Long countByEmployeeProfile_Id(Integer employeeProfileId);

    // 根据公司名称统计评价数量
    @Query("SELECT COUNT(we) FROM WorkEvaluation we WHERE we.employeeProfile.companyName = :companyName")
    Long countByCompanyName(@Param("companyName") String companyName);

    // 根据评价周期查找评价
    @Query("SELECT we FROM WorkEvaluation we WHERE we.employeeProfile.id = :employeeProfileId AND we.evaluationPeriod = :evaluationPeriod")
    List<WorkEvaluation> findByEmployeeProfileAndPeriod(@Param("employeeProfileId") Integer employeeProfileId,
                                                        @Param("evaluationPeriod") LocalDate evaluationPeriod);

    // 添加缺失的方法：计算员工平均分
    @Query("SELECT AVG(we.score) FROM WorkEvaluation we WHERE we.employeeProfile.id = :employeeProfileId")
    Double calculateAverageScoreByEmployeeProfile(@Param("employeeProfileId") Integer employeeProfileId);

    // 可选：根据评价类型统计员工评价数量
    @Query("SELECT COUNT(we) FROM WorkEvaluation we WHERE we.employeeProfile.id = :employeeProfileId AND we.evaluationType = :evaluationType")
    Long countByEmployeeProfileIdAndEvaluationType(@Param("employeeProfileId") Integer employeeProfileId,
                                                   @Param("evaluationType") WorkEvaluation.EvaluationType evaluationType);

    // 可选：查找特定评价周期的所有评价
    List<WorkEvaluation> findByEvaluationPeriod(LocalDate evaluationPeriod);

    // 可选：查找公司中特定评价周期的评价
    @Query("SELECT we FROM WorkEvaluation we WHERE we.employeeProfile.companyName = :companyName AND we.evaluationPeriod = :evaluationPeriod")
    List<WorkEvaluation> findByCompanyNameAndEvaluationPeriod(@Param("companyName") String companyName,
                                                              @Param("evaluationPeriod") LocalDate evaluationPeriod);

    // 可选：根据评价人查找评价
    List<WorkEvaluation> findByEvaluatorId(Long evaluatorId);

    // 可选：获取员工最近N条评价
    @Query("SELECT we FROM WorkEvaluation we WHERE we.employeeProfile.id = :employeeProfileId ORDER BY we.evaluationDate DESC LIMIT :limit")
    List<WorkEvaluation> findRecentByEmployeeProfileId(@Param("employeeProfileId") Integer employeeProfileId,
                                                       @Param("limit") int limit);

    // 可选：统计员工不同分数段的数量
    @Query("SELECT COUNT(we) FROM WorkEvaluation we WHERE we.employeeProfile.id = :employeeProfileId AND we.score >= :minScore AND we.score < :maxScore")
    Long countByEmployeeProfileIdAndScoreRange(@Param("employeeProfileId") Integer employeeProfileId,
                                               @Param("minScore") Double minScore,
                                               @Param("maxScore") Double maxScore);
}