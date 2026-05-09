package cn.edu.zjut.entity;

import cn.edu.zjut.bean.EmployeeProfile;
import cn.edu.zjut.bean.AccessStatus;
import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cross_organization_access")
@Data
public class CrossOrganizationAccess {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "requesting_company_name", nullable = false)
    private String requestingCompanyName;

    @ManyToOne
    @JoinColumn(name = "target_employee_profile_id", nullable = false)
    private EmployeeProfile targetEmployeeProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_purpose", nullable = false)
    private AccessPurpose accessPurpose;

    @Column(name = "job_position")
    private String jobPosition;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_status")
    private AccessStatus accessStatus = AccessStatus.PENDING;

    @ManyToOne
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "access_token", unique = true)
    private String accessToken;

    @Column(name = "token_expires_at")
    private LocalDateTime tokenExpiresAt;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "last_viewed_at")
    private LocalDateTime lastViewedAt;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum AccessPurpose {
        招聘背调, 合作评估, 其他
    }


}

