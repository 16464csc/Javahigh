package org.example.nowspringboot1.interceptor;

import com.alibaba.fastjson.JSON;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.nowspringboot1.entities.ApiResult;
import org.example.nowspringboot1.proxy.ValidationInvocationHandler;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

//参数校验拦截器  实现自定义注解的规则

@Component
public class ValidationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) return true;

        for (MethodParameter param : handlerMethod.getMethodParameters()) {
            if (!param.hasParameterAnnotation(RequestBody.class)) continue;

            Class<?> paramType = param.getParameterType();
            if (!isEntityClass(paramType)) continue;

            String body = new String(request.getInputStream().readAllBytes(),
                    request.getCharacterEncoding() != null ? request.getCharacterEncoding() : "UTF-8");

            if (body == null || body.isEmpty()) continue;

            Object entity = JSON.parseObject(body, paramType);
            try {
                ValidationInvocationHandler.validate(entity);
            } catch (IllegalArgumentException e) {
                response.setContentType("application/json;charset=utf-8");
                response.getWriter().write(JSON.toJSONString(ApiResult.fail(e.getMessage())));
                return false;
            }
        }

        return true;
    }

    private boolean isEntityClass(Class<?> clazz) {
        String packageName = clazz.getPackageName();
        return packageName.startsWith("org.example.nowspringboot1.entities");
    }
}
