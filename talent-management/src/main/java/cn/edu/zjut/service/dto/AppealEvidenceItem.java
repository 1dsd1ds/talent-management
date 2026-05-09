package cn.edu.zjut.service.dto;

import lombok.Data;

@Data
public class AppealEvidenceItem {
    private String type;        // 材料类型: text/image/file
    private String content;     // 内容或文件URL
    private String fileName;    // 文件名
    private String mimeType;    // MIME类型
    private Long fileSize;      // 文件大小(字节)
}