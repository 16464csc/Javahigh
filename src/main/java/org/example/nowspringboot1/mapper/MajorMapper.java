package org.example.nowspringboot1.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.nowspringboot1.entities.Major;

import java.util.List;

@Mapper
public interface MajorMapper {
    List<Major> getAllMajors();

    Major findById(Integer id);

    int insert(Major major);

    int update(Major major);

    int deleteById(Integer id);
}
