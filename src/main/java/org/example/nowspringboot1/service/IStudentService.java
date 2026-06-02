package org.example.nowspringboot1.service;

import org.example.nowspringboot1.entities.LoginResponse;
import org.example.nowspringboot1.entities.Student;

import java.util.List;

public interface IStudentService {
    List<Student> getStudents();

    List<Student> queryStudents(String code, String name);

    Student getStudentByCode(String stuCode);

    void addStudent(Student student);

    void updateStudent(Student student);

    void deleteStudent(String stuCode);

    LoginResponse login(String stuCode, String stuName);

    Student getStudentByToken(String token);
}
