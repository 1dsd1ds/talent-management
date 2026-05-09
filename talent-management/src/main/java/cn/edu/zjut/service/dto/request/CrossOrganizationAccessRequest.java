package cn.edu.zjut.service.dto.request;

import cn.edu.zjut.entity.CrossOrganizationAccess;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class CrossOrganizationAccessRequest {
    @NotBlank(message = "目标员工ID不能为空")
    private String targetEmployeeId;

    @NotBlank(message = "目标公司名称不能为空")
    private String targetCompanyName;

    @NotNull(message = "访问目的不能为空")
    private CrossOrganizationAccess.AccessPurpose accessPurpose;

    private String jobPosition;
    private String purposeDescription;
}