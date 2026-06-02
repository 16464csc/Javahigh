package org.example.nowspringboot1.proxy;

import org.example.nowspringboot1.annotation.LogOperation;
import org.example.nowspringboot1.annotation.RequirePermission;
import org.example.nowspringboot1.mapper.OperationLogMapper;
import org.example.nowspringboot1.util.SecurityContext;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class ServiceProxyFactory {

    @SuppressWarnings("unchecked")
    public static <T> T createProxy(T target, Class<T> interfaceType, OperationLogMapper logMapper) {
        LoggingInvocationHandler loggingHandler = new LoggingInvocationHandler(logMapper);

        return (T) Proxy.newProxyInstance(
                interfaceType.getClassLoader(),
                new Class<?>[]{interfaceType},
                (proxy, method, args) -> {
                    // 1. 权限验证 — 检查 @RequirePermission
                    RequirePermission requirePerm = method.getAnnotation(RequirePermission.class);
                    if (requirePerm != null) {
                        String userRole = SecurityContext.getCurrentUser() != null
                                ? SecurityContext.getCurrentUser().getRole()
                                : null;
                        PermissionInvocationHandler.checkPermission(requirePerm.value(), userRole);
                    }

                    // 2. 执行目标方法
                    LogOperation logOp = method.getAnnotation(LogOperation.class);
                    Object result = null;
                    Throwable error = null;
                    try {
                        result = method.invoke(target, args);
                    } catch (Exception e) {
                        error = e instanceof java.lang.reflect.InvocationTargetException
                                ? ((java.lang.reflect.InvocationTargetException) e).getTargetException()
                                : e;
                        throw error instanceof RuntimeException ? (RuntimeException) error : new RuntimeException(error);
                    } finally {
                        // 4. 日志记录 — 标记了 @LogOperation 的方法自动记录
                        if (logOp != null) {
                            loggingHandler.log(method, args, logOp.value(),
                                    error == null ? result : null, error);
                        }
                    }
                    return result;
                }
        );
    }
}
