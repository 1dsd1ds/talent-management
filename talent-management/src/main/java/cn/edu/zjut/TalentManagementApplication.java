package cn.edu.zjut;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TalentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(TalentManagementApplication.class, args);
        System.out.println("跨组织人才管理系统启动成功！");
        System.out.println("访问地址: http://localhost:8080");
    }
}
