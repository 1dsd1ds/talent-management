package cn.edu.zjut.service.dto.request;

import cn.edu.zjut.bean.EmploymentStatus;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class CreateEmployeeProfileRequest {

    @NotBlank(message = "员工ID不能为空")
    private String employeeId;

    @NotBlank(message = "员工姓名不能为空")
    private String name;

    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    private String email;

    @NotBlank(message = "部门不能为空")
    private String department;

    @NotBlank(message = "职位不能为空")
    private String position;

    @NotNull(message = "入职日期不能为空")
    private LocalDate entryDate;

    private LocalDate departureDate;

    private EmploymentStatus employmentStatus = EmploymentStatus.在职;
}