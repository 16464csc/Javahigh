package org.example.nowspringboot1.service;

import com.alibaba.fastjson.JSON;
import org.example.nowspringboot1.entities.LoginResponse;
import org.example.nowspringboot1.entities.LoginSession;
import org.example.nowspringboot1.entities.Student;
import org.example.nowspringboot1.mapper.LoginSessionMapper;
import org.example.nowspringboot1.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class StudentService implements IStudentService {

    @Autowired
    StudentMapper studentMapper;

    @Autowired
    LoginSessionMapper loginSessionMapper;

    @Override
    public List<Student> getStudents() {
        return studentMapper.getAllStudents();
    }

    @Override
    public List<Student> queryStudents(String code, String name) {
        return studentMapper.queryStudents(code, name);
    }

    @Override
    public Student getStudentByCode(String stuCode) {
        return studentMapper.findByCode(stuCode);
    }

//实现登录功能
    @Override
    public LoginResponse login(String stuCode, String stuName) {
        if (stuCode == null || stuCode.trim().isEmpty() || stuName == null || stuName.trim().isEmpty()) {
            throw new IllegalArgumentException("学号或姓名不能为空");
        }

        Student student = studentMapper.findByCode(stuCode);
        if (student == null || student.getStuName() == null || !stuName.equals(student.getStuName())) {
            throw new IllegalArgumentException("学号或姓名错误");
        }


//生成对应的token数值
        String token = UUID.randomUUID().toString();
        LoginSession session = new LoginSession();
        session.setToken(token);
        session.setStuCode(stuCode);
        session.setRevoked(0);
        loginSessionMapper.insert(session);

        return new LoginResponse(token, student);
    }



    @Override
    public Student getStudentByToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        LoginSession session = loginSessionMapper.findByToken(token);
        if (session == null) {
            return null;
        }
        if (session.getRevoked() != null && session.getRevoked() != 0) {
            return null;
        }
        return studentMapper.findByCode(session.getStuCode());
    }


    //添加学生的功能
    @Override
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        if (student.getStuName() == null || student.getStuName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (student.getStuCode() == null || student.getStuCode().trim().isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }

        Student exists = studentMapper.findByCode(student.getStuCode());
        if (exists != null) {
            throw new IllegalArgumentException("学号已存在: " + student.getStuCode());
        }

        studentMapper.insert(student);
    }



    @Override
    public void updateStudent(Student student) {
        if (student == null || student.getStuCode() == null || student.getStuCode().trim().isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }
        Student exists = studentMapper.findByCode(student.getStuCode());
        if (exists == null) {
            throw new IllegalArgumentException("未找到学号为 " + student.getStuCode() + " 的学生");
        }
        studentMapper.update(student);
    }

    @Override
    public void deleteStudent(String stuCode) {
        if (stuCode == null || stuCode.trim().isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }
        Student exists = studentMapper.findByCode(stuCode);
        if (exists == null) {
            throw new IllegalArgumentException("未找到学号为 " + stuCode + " 的学生");
        }
        studentMapper.deleteByCode(stuCode);
    }

    @Override
    public String toString() {
        return JSON.toJSONString(getStudents());
    }
}
