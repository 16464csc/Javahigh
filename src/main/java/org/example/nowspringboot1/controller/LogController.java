package org.example.nowspringboot1.controller;

import org.example.nowspringboot1.annotation.RequirePermission;
import org.example.nowspringboot1.entities.ApiResult;
import org.example.nowspringboot1.entities.OperationLog;
import org.example.nowspringboot1.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/logs")
@CrossOrigin(origins = "*")
@RequirePermission("admin")
public class LogController {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @GetMapping
    public ApiResult<List<OperationLog>> getLogs() {
        try {
            return ApiResult.ok("查询成功", operationLogMapper.findAll());
        } catch (Exception e) {
            return ApiResult.fail("查询失败: " + e.getMessage());
        }
    }
}
