package org.example.nowspringboot1.interceptor;

import com.alibaba.fastjson.JSON;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.nowspringboot1.annotation.LogOperation;
import org.example.nowspringboot1.entities.OperationLog;
import org.example.nowspringboot1.mapper.OperationLogMapper;
import org.example.nowspringboot1.util.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

//操作日志拦截器

@Component
public class LogOperationInterceptor implements HandlerInterceptor {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();
            LogOperation logOp = method.getAnnotation(LogOperation.class);
            if (logOp != null) {
                request.setAttribute("_log_operation", logOp.value());
                request.setAttribute("_log_method", method);
                request.setAttribute("_log_start_time", System.currentTimeMillis());
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod)) return;

        String operationDesc = (String) request.getAttribute("_log_operation");
        if (operationDesc == null) return;

        Method method = (Method) request.getAttribute("_log_method");

        OperationLog log = new OperationLog();
        log.setOperator(SecurityContext.getCurrentUser() != null
                ? SecurityContext.getCurrentUser().getStuCode()
                : "anonymous");
        log.setOperation(operationDesc);
        log.setMethodName(method.getDeclaringClass().getSimpleName() + "." + method.getName());
        log.setParams(JSON.toJSONString(request.getParameterMap()));
        log.setResult(ex != null ? "失败: " + ex.getMessage() : "成功");
        log.setCreateTime(LocalDateTime.now());

        try {
            operationLogMapper.insert(log);
        } catch (Exception e) {
            System.err.println("操作日志记录失败: " + e.getMessage());
        }
    }
}
