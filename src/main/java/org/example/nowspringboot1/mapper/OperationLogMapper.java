package org.example.nowspringboot1.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.nowspringboot1.entities.OperationLog;

import java.util.List;

@Mapper
public interface OperationLogMapper {
    int insert(OperationLog log);

    List<OperationLog> findAll();
}
