package cn.edu.zjut.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 企业信息
    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "unified_social_credit")
    private String unifiedSocialCredit;

    private String industry;

    private String scale;

    @Column(name = "company_contact_person")
    private String companyContactPerson;

    @Column(name = "company_contact_phone")
    private String companyContactPhone;

    @Column(name = "company_email")
    private String companyEmail;

    @Column(name = "company_address")
    private String companyAddress;

    // 用户基本信息
    @Column(unique = true, nullable = false)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "real_name", nullable = false)
    private String realName;

    private String email;
    private String phone;

    @Column(nullable = false)
    private String role;

    private String department;
    private String position;

    @Column(name = "employee_profile_id")
    private Long employeeProfileId;

    // 状态和时间
    private String status = "active";

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}