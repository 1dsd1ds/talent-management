package cn.edu.zjut.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private boolean success;
    private String message;
    private String token;
    private String refreshToken;  // 新增刷新Token字段
    private String username;
    private String role;
    private String companyName;
    private String email;  // 新增邮箱字段
    private Long employeeProfileId;
}