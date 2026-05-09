package cn.edu.zjut.entity;

import cn.edu.zjut.bean.AppealStatus;
import cn.edu.zjut.bean.WorkEvaluation;
import cn.edu.zjut.service.dto.AppealEvidenceItem;
import cn.edu.zjut.util.AppealEvidenceConverter;
import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "appeals")
@Data
public class Appeal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "employee_user_id", nullable = false)
    private User employeeUser;

    @ManyToOne
    @JoinColumn(name = "work_evaluation_id", nullable = false)
    private WorkEvaluation workEvaluation;

    @Column(name = "appeal_reason", columnDefinition = "TEXT", nullable = false)
    private String appealReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "appeal_status")
    private AppealStatus appealStatus = AppealStatus.PENDING;


    @ManyToOne
    @JoinColumn(name = "processor_id")
    private User processor;

    @Column(name = "process_result", columnDefinition = "TEXT")
    private String processResult;

    @Column(name = "process_notes", columnDefinition = "TEXT")
    private String processNotes;

    @Column(name = "appealed_at")
    private LocalDateTime appealedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Convert(converter = AppealEvidenceConverter.class)
    @Column(name = "appeal_evidence", columnDefinition = "TEXT")
    private List<AppealEvidenceItem> appealEvidence;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}