package org.example.nowspringboot1.proxy;

import com.alibaba.fastjson.JSON;
import org.example.nowspringboot1.entities.OperationLog;
import org.example.nowspringboot1.mapper.OperationLogMapper;
import org.example.nowspringboot1.util.SecurityContext;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

public class LoggingInvocationHandler {

    private final OperationLogMapper logMapper;

    public LoggingInvocationHandler(OperationLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public void log(Method method, Object[] args, String operationDesc, Object result, Throwable error) {
        OperationLog log = new OperationLog();
        String operator = SecurityContext.getCurrentUser() != null
                ? SecurityContext.getCurrentUser().getStuCode()
                : "anonymous";
        log.setOperator(operator);
        log.setOperation(operationDesc != null ? operationDesc : method.getName());
        log.setMethodName(method.getDeclaringClass().getSimpleName() + "." + method.getName());
        log.setParams(args != null ? JSON.toJSONString(args) : "");
        log.setResult(error != null ? "失败: " + error.getMessage() : "成功");
        log.setCreateTime(LocalDateTime.now());

        try {
            logMapper.insert(log);
        } catch (Exception e) {
            // 日志记录失败不应影响主业务
            System.err.println("日志记录失败: " + e.getMessage());
        }
    }
}
