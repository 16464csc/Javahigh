package org.example.nowspringboot1.interceptor;

import com.alibaba.fastjson.JSON;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.nowspringboot1.annotation.RequirePermission;
import org.example.nowspringboot1.entities.ApiResult;
import org.example.nowspringboot1.util.SecurityContext;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

//权限验证拦截器

@Component
public class RequirePermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod)) return true;

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequirePermission requirePerm = handlerMethod.getMethodAnnotation(RequirePermission.class);

        // 类级别注解（降级为方法级别不存在时使用）
        if (requirePerm == null) {
            requirePerm = handlerMethod.getBeanType().getAnnotation(RequirePermission.class);
        }

        if (requirePerm != null) {
            String userRole = SecurityContext.getCurrentUser() != null
                    ? SecurityContext.getCurrentUser().getRole()
                    : null;

            String requiredRole = requirePerm.value();
            if ("admin".equals(requiredRole) && !"admin".equals(userRole)) {
                response.setContentType("application/json;charset=utf-8");
                response.getWriter().write(JSON.toJSONString(
                        ApiResult.fail("权限不足，需要 " + requiredRole + " 角色，当前角色: "
                                + (userRole != null ? userRole : "未登录"))
                ));
                return false;
            }
        }

        return true;
    }
}
