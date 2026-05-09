package cn.edu.zjut.config;

import cn.edu.zjut.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PermissionService permissionService;

    @Override
    public void run(String... args) throws Exception {
        permissionService.initializePermissions();
    }
}