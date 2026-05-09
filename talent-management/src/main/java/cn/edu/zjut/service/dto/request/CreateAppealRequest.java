package cn.edu.zjut.service.dto.request;

import cn.edu.zjut.service.dto.AppealEvidenceItem;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Data
public class CreateAppealRequest {

    @NotNull(message = "工作评价ID不能为空")
    private Integer workEvaluationId;

    @NotBlank(message = "申诉理由不能为空")
    private String appealReason;

    private List<AppealEvidenceItem> appealEvidence;
}