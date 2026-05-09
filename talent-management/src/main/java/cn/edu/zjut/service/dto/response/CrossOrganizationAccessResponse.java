package cn.edu.zjut.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrossOrganizationAccessResponse {
    private Integer id;
    private String requestingCompanyName;
    private String targetCompanyName;
    private String targetEmployeeName;
    private String accessPurpose;
    private String accessStatus;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String accessToken;
    private LocalDateTime tokenExpiresAt;
    private Integer viewCount;
    private String createdBy;
    private LocalDateTime createdAt;
}