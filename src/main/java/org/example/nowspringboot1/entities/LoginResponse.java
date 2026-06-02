package org.example.nowspringboot1.entities;
//生成token
public class LoginResponse {
    private String token;
    private Student student;

    public LoginResponse() {
    }

    public LoginResponse(String token, Student student) {
        this.token = token;
        this.student = student;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
}

