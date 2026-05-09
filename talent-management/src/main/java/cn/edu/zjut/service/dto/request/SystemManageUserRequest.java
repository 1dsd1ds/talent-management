package cn.edu.zjut.service.dto.request;

import lombok.Data;

@Data
public class SystemManageUserRequest {
    private String realName;
    private String email;
    private String phone;
    private String companyName;
    private String department;
    private String position;
    private String role;
    private String status;
}