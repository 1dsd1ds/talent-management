package cn.edu.zjut.repository;

import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.bean.EmploymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeProfileRepository extends JpaRepository<EmployeeProfile, Integer> {

    // 根据公司名称和在职状态统计员工数量
    @Query("SELECT COUNT(ep) FROM EmployeeProfile ep " +
            "WHERE ep.companyName = :companyName AND ep.employmentStatus = :status")
    Long countByCompanyNameAndEmploymentStatus(@Param("companyName") String companyName,
                                               @Param("status") String status);

    @Query("SELECT COUNT(ep) FROM EmployeeProfile ep " +
            "WHERE ep.companyName = :companyName AND ep.employmentStatus = :status")
    Long countByCompanyNameAndEmploymentStatus(@Param("companyName") String companyName,
                                               @Param("status") EmploymentStatus status);
    // 根据公司名称查找所有员工档案
    List<EmployeeProfile> findAllByCompanyName(String companyName);

    // 根据创建者查找
    List<EmployeeProfile> findAllByCreatedBy_Id(Long userId);
    Optional<EmployeeProfile> findTopByCreatedBy_Id(Long userId);
    // 根据身份证哈希查找（用于去重验证）
    @Query("SELECT ep FROM EmployeeProfile ep WHERE ep.idCardHash = :idCardHash")
    Optional<EmployeeProfile> findByIdCardHash(@Param("idCardHash") String idCardHash);

    // 根据手机号哈希查找（用于去重验证）
    @Query("SELECT ep FROM EmployeeProfile ep WHERE ep.phoneHash = :phoneHash")
    Optional<EmployeeProfile> findByPhoneHash(@Param("phoneHash") String phoneHash);

    @Query("SELECT ep FROM EmployeeProfile ep WHERE ep.companyName = :companyName AND ep.name = :realName")
    Optional<EmployeeProfile> findByCompanyNameAndRealName(
            @Param("companyName") String companyName,
            @Param("realName") String realName
    );
    // 统计公司内的员工数量
    Long countByCompanyName(String companyName);

    // 添加缺失的方法：根据公司名称和员工ID查找
    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT ep FROM EmployeeProfile ep WHERE ep.companyName = :companyName AND ep.employeeId = :employeeId")
    Optional<EmployeeProfile> findByCompanyNameAndEmployeeId(
            @Param("companyName") String companyName,
            @Param("employeeId") String employeeId
    );
    // 查找所有公司名称（去重）
    @Query("SELECT DISTINCT ep.companyName FROM EmployeeProfile ep")
    List<String> findAllCompanyNames();

}