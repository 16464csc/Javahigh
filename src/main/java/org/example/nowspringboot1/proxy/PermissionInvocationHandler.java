package org.example.nowspringboot1.proxy;

public class PermissionInvocationHandler {

    private static final String ROLE_ADMIN = "admin";

    public static void checkPermission(String requiredRole, String userRole) {
        if (requiredRole == null) return;

        if (ROLE_ADMIN.equals(requiredRole) && !ROLE_ADMIN.equals(userRole)) {
            throw new SecurityException("权限不足，需要 " + requiredRole + " 角色，当前角色: " + (userRole != null ? userRole : "未登录"));
        }
    }
}
