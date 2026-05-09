package cn.edu.zjut.service.dto.response;

import cn.edu.zjut.bean.EmploymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProfileResponse {
    private Integer id;
    private String employeeId;
    private String name;
    private String email;
    private String department;
    private String position;
    private LocalDate entryDate;
    private LocalDate departureDate;
    private EmploymentStatus employmentStatus;
    private String companyName;
    private String createdBy;
    private LocalDateTime createdAt;
}