package org.example.nowspringboot1.util;

import org.example.nowspringboot1.entities.Student;

public class SecurityContext {
    private static final ThreadLocal<Student> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(Student student) {
        currentUser.set(student);
    }

    public static Student getCurrentUser() {
        return currentUser.get();
    }

    public static void clear() {
        currentUser.remove();
    }
}
