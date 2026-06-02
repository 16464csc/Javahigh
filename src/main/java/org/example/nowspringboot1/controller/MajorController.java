package org.example.nowspringboot1.controller;

import org.example.nowspringboot1.annotation.LogOperation;
import org.example.nowspringboot1.annotation.RequirePermission;
import org.example.nowspringboot1.entities.ApiResult;
import org.example.nowspringboot1.entities.Major;
import org.example.nowspringboot1.mapper.MajorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/majors")
@CrossOrigin(origins = "*")
public class MajorController {

    @Autowired
    private MajorMapper majorMapper;

    @LogOperation("查询所有专业")
    @GetMapping
    public ApiResult<List<Major>> getAllMajors() {
        try {
            return ApiResult.ok("查询成功", majorMapper.getAllMajors());
        } catch (Exception e) {
            return ApiResult.fail("查询失败: " + e.getMessage());
        }
    }

    @LogOperation("查询专业详情")
    @GetMapping("/{id}")
    public ApiResult<Major> getMajor(@PathVariable Integer id) {
        try {
            Major major = majorMapper.findById(id);
            if (major == null) {
                return ApiResult.fail("未找到该专业");
            }
            return ApiResult.ok("查询成功", major);
        } catch (Exception e) {
            return ApiResult.fail("查询失败: " + e.getMessage());
        }
    }

    @LogOperation("新增专业")
    @PostMapping
    @RequirePermission("admin")
    public ApiResult<Void> addMajor(@RequestBody(required = false) Major major) {
        try {
            if (major == null || major.getMajorName() == null || major.getMajorName().trim().isEmpty()) {
                return ApiResult.fail("专业名称不能为空");
            }
            majorMapper.insert(major);
            return ApiResult.ok("新增成功", null);
        } catch (Exception e) {
            return ApiResult.fail("新增失败: " + e.getMessage());
        }
    }

    @LogOperation("修改专业")
    @PutMapping("/{id}")
    @RequirePermission("admin")
    public ApiResult<Void> updateMajor(@PathVariable Integer id, @RequestBody(required = false) Major major) {
        try {
            if (major == null || major.getMajorName() == null || major.getMajorName().trim().isEmpty()) {
                return ApiResult.fail("专业名称不能为空");
            }
            major.setId(id);
            majorMapper.update(major);
            return ApiResult.ok("修改成功", null);
        } catch (Exception e) {
            return ApiResult.fail("修改失败: " + e.getMessage());
        }
    }

    @LogOperation("删除专业")
    @DeleteMapping("/{id}")
    @RequirePermission("admin")
    public ApiResult<Void> deleteMajor(@PathVariable Integer id) {
        try {
            majorMapper.deleteById(id);
            return ApiResult.ok("删除成功", null);
        } catch (Exception e) {
            return ApiResult.fail("删除失败: " + e.getMessage());
        }
    }
}
