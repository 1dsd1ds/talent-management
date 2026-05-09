package cn.edu.zjut.bean;

import cn.edu.zjut.entity.User;
import lombok.Data;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "work_evaluations")
@Data
public class WorkEvaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "employee_profile_id", nullable = false)
    private EmployeeProfile employeeProfile;

    @ManyToOne
    @JoinColumn(name = "evaluator_id", nullable = false)
    private User evaluator;

    @Enumerated(EnumType.STRING)
    @Column(name = "evaluation_type", nullable = false)
    private EvaluationType evaluationType;

    @Column(name = "evaluation_period", nullable = false)
    private LocalDate evaluationPeriod;

    private BigDecimal score;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "has_major_violation")
    private Boolean hasMajorViolation = false;

    @Column(name = "violation_details", columnDefinition = "TEXT")
    private String violationDetails;

    @Column(name = "evaluation_date", nullable = false)
    private LocalDate evaluationDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    public enum EvaluationType {
        绩效, 出勤, 综合, 主观评价
    }
}

