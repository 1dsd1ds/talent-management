package cn.edu.zjut.service.dto.request;

import cn.edu.zjut.bean.EmploymentStatus;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 员工档案更新请求
 * 注意：出于安全与一致性考虑，本接口不允许直接修改身份证与手机号
 */
@Data
public class UpdateEmployeeProfileRequest {

    // 可修改字段（均为可选，传入则更新）
    private String name;

    private String email;

    private String department;

    private String position;

    private LocalDate entryDate;

    private LocalDate departureDate;

    private EmploymentStatus employmentStatus;
}

