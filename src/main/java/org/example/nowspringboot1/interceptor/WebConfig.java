package org.example.nowspringboot1.interceptor;

import org.example.nowspringboot1.mapper.OperationLogMapper;
import org.example.nowspringboot1.proxy.ServiceProxyFactory;
import org.example.nowspringboot1.service.IStudentService;
import org.example.nowspringboot1.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LogOperationInterceptor logOperationInterceptor;

    @Autowired
    private RequirePermissionInterceptor requirePermissionInterceptor;

    @Autowired
    private ValidationInterceptor validationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 验证拦截器（最先执行）
        registry.addInterceptor(validationInterceptor)
                .addPathPatterns("/rest/**");

        // 权限验证拦截器
        registry.addInterceptor(requirePermissionInterceptor)
                .addPathPatterns("/rest/**");

        // 操作日志拦截器
        registry.addInterceptor(logOperationInterceptor)
                .addPathPatterns("/rest/**");
    }

    @Bean
    public IStudentService studentServiceProxy(StudentService studentService,
                                                OperationLogMapper operationLogMapper) {
        // 使用 JDK 动态代理包装服务层，实现验证、权限、日志的自动增强
        return ServiceProxyFactory.createProxy(studentService, IStudentService.class, operationLogMapper);
    }
}
