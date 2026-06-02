package org.example.nowspringboot1.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.nowspringboot1.entities.Student;

import java.util.List;

@Mapper
public interface StudentMapper {
    List<Student> getAllStudents();

    List<Student> queryStudents(String code, String name);

    Student findByCode(String stuCode);

    int insert(Student student);

    int update(Student student);

    int deleteByCode(String stuCode);
}
