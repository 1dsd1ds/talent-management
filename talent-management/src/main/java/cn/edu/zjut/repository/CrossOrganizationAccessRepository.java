package cn.edu.zjut.repository;

import cn.edu.zjut.bean.AccessStatus;
import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.entity.CrossOrganizationAccess;
import cn.edu.zjut.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CrossOrganizationAccessRepository extends JpaRepository<CrossOrganizationAccess, Integer> {

    /**
     * 根据访问令牌和状态查找访问记录
     */
    Optional<CrossOrganizationAccess> findByAccessTokenAndAccessStatus(String accessToken,
                                                                       AccessStatus status);

    /**
     * 根据请求公司、目标员工档案和状态列表查找访问记录
     */
    @Query("SELECT ca FROM CrossOrganizationAccess ca WHERE " +
            "ca.requestingCompanyName = :requestingCompanyName AND " +
            "ca.targetEmployeeProfile = :targetProfile AND " +
            "ca.accessStatus IN :statuses")
    List<CrossOrganizationAccess> findByRequestingCompanyNameAndTargetEmployeeProfileAndStatusIn(
            @Param("requestingCompanyName") String requestingCompanyName,
            @Param("targetProfile") EmployeeProfile targetProfile,
            @Param("statuses") List<AccessStatus> statuses);

    /**
     * 根据目标公司名称和状态查找访问记录
     */
    @Query("SELECT ca FROM CrossOrganizationAccess ca WHERE " +
            "ca.targetEmployeeProfile.companyName = :companyName AND " +
            "ca.accessStatus = :status")
    List<CrossOrganizationAccess> findByTargetEmployeeProfile_CompanyNameAndAccessStatus(
            @Param("companyName") String companyName,
            @Param("status") AccessStatus status);
    @Query("SELECT COUNT(ca) FROM CrossOrganizationAccess ca " +
            "WHERE ca.targetEmployeeProfile.companyName = :companyName AND ca.accessStatus = :status")
    Long CountByCompanyNameAndAccessStatus(
            @Param("companyName") String companyName,
            @Param("status") AccessStatus status);
    /**
     * 根据创建者和请求公司名称查找访问记录
     */
    List<CrossOrganizationAccess> findByCreatedByAndRequestingCompanyName(User createdBy,
                                                                          String requestingCompanyName);

    /**
     * 根据请求公司名称查找访问记录
     */
    List<CrossOrganizationAccess> findByRequestingCompanyName(String requestingCompanyName);

    /**
     * 根据目标公司名称查找访问记录
     */
    @Query("SELECT ca FROM CrossOrganizationAccess ca WHERE " +
            "ca.targetEmployeeProfile.companyName = :companyName")
    List<CrossOrganizationAccess> findByTargetCompanyName(@Param("companyName") String companyName);

    /**
     * 根据创建者和状态查找访问记录
     */
    List<CrossOrganizationAccess> findByCreatedByAndAccessStatus(User createdBy,
                                                                 AccessStatus status);

    /**
     * 根据审批者和状态查找访问记录
     */
    List<CrossOrganizationAccess> findByApprovedByAndAccessStatus(User approvedBy,
                                                                  AccessStatus status);

    /**
     * 查找过期的访问记录（令牌过期时间早于当前时间且状态为已批准）
     */
    @Query("SELECT ca FROM CrossOrganizationAccess ca WHERE " +
            "ca.accessStatus = 'APPROVED' AND " +
            "ca.tokenExpiresAt < :now")
    List<CrossOrganizationAccess> findExpiredAccess(@Param("now") LocalDateTime now);

    /**
     * 统计公司的申请数量
     */
    Long countByRequestingCompanyName(String companyName);

    /**
     * 统计公司的批准申请数量
     */
    Long countByRequestingCompanyNameAndAccessStatus(String companyName,
                                                     AccessStatus status);

    /**
     * 根据员工档案查找所有访问记录
     */
    List<CrossOrganizationAccess> findByTargetEmployeeProfile(EmployeeProfile employeeProfile);

    /**
     * 查找特定时间段内的访问记录
     */
    List<CrossOrganizationAccess> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}