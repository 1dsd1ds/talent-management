package cn.edu.zjut.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String companyName;

    private String department;

    @Column(nullable = false)
    private String action;

    private String target;

    @Column(nullable = false)
    private String status;   // 状态：SUCCESS, FAILED, PENDING

    private String type;

    private String link;

    @Column(nullable = false)
    private String ipAddress;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
    }
}