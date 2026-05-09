package cn.edu.zjut.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "performance_scores")
public class PerformanceScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long employeeId;

    @Column(nullable = false)
    private String employeeName;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String period;  // 绩效周期：2024-Q1, 2024-01

    @Column(nullable = false)
    private Double score;

    private String level;  // A, B, C, D

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date evaluationDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = new Date();
        }
        if (evaluationDate == null) {
            evaluationDate = new Date();
        }
    }
}