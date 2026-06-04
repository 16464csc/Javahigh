package org.example.nowspringboot1.controller;

import org.example.nowspringboot1.annotation.LogOperation;
import org.example.nowspringboot1.annotation.RequirePermission;
import org.example.nowspringboot1.entities.ApiResult;
import org.example.nowspringboot1.entities.LoginRequest;
import org.example.nowspringboot1.entities.LoginResponse;
import org.example.nowspringboot1.entities.Student;
import org.example.nowspringboot1.service.IStudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/my")
@CrossOrigin(origins = "*")
public class MyRestController {

    @Autowired
    private IStudentService studentService; // 使用接口类型，注入的是动态代理对象



    @RequestMapping(path = "/hello", method = RequestMethod.GET)
    public String hello() {
        return "hello";
    }



    @PostMapping("/login")
    public ApiResult<LoginResponse> login(@RequestBody(required = false) LoginRequest request) {
        try {
            if (request == null) {
                return ApiResult.fail("请求体不能为空");
            }
            LoginResponse resp = studentService.login(request.getStuCode(), request.getStuName());
            return ApiResult.ok("登录成功", resp);
        } catch (Exception e) {
            return ApiResult.fail(e.getMessage());
        }
    }

    @LogOperation("查询学生列表")
    @RequestMapping(path = "/getStudents", method = RequestMethod.GET)
    public ApiResult<List<Student>> getStudents(@RequestParam(required = false) String name) {
        try {
            return ApiResult.ok("查询成功", studentService.queryStudents(null, name));
        } catch (Exception e) {
            return ApiResult.fail("查询失败: " + e.getMessage());
        }
    }

    @LogOperation("条件查询学生")
    @GetMapping("/students")
    public ApiResult<List<Student>> students(@RequestHeader(value = "X-Token", required = false) String token,
                                             @RequestParam(required = false) String code,
                                             @RequestParam(required = false) String name) {
        try {
            Student me = studentService.getStudentByToken(token);
            if (me == null) {
                return ApiResult.fail("未登录或 token 无效");
            }
            return ApiResult.ok("查询成功", studentService.queryStudents(code, name));
        } catch (Exception e) {
            return ApiResult.fail("查询失败: " + e.getMessage());
        }
    }

    @LogOperation("查看学生详情")
    @GetMapping("/students/{stuCode}")
    public ApiResult<Student> studentDetail(@RequestHeader(value = "X-Token", required = false) String token,
                                            @PathVariable String stuCode) {
        try {
            Student me = studentService.getStudentByToken(token);
            if (me == null) {
                return ApiResult.fail("未登录或 token 无效");
            }
            Student s = studentService.getStudentByCode(stuCode);
            if (s == null) {
                return ApiResult.fail("未找到学号为 " + stuCode + " 的学生");
            }
            return ApiResult.ok("查询成功", s);
        } catch (Exception e) {
            return ApiResult.fail("查询失败: " + e.getMessage());
        }
    }

    @LogOperation("新增学生")
    @PostMapping("/addStudent")
    @RequirePermission("admin")
    public ApiResult<Void> addStudentWithToken(@RequestHeader(value = "X-Token", required = false) String token,
                                               @RequestBody(required = false) Student student) {
        try {
            studentService.addStudent(student);
            return ApiResult.ok("新增成功", null);
        } catch (Exception e) {
            return ApiResult.fail("新增失败: " + e.getMessage());
        }
    }

    @LogOperation("修改学生信息")
    @PutMapping("/students/{stuCode}")
    @RequirePermission("admin")
    public ApiResult<Void> updateStudent(@RequestHeader(value = "X-Token", required = false) String token,
                                         @PathVariable String stuCode,
                                         @RequestBody(required = false) Student student) {
        try {
            if (student == null) {
                return ApiResult.fail("请求体不能为空");
            }
            student.setStuCode(stuCode);
            studentService.updateStudent(student);
            return ApiResult.ok("修改成功", null);
        } catch (Exception e) {
            return ApiResult.fail("修改失败: " + e.getMessage());
        }
    }

    @LogOperation("删除学生")
    @DeleteMapping("/students/{stuCode}")
    @RequirePermission("admin")
    public ApiResult<Void> deleteStudent(@RequestHeader(value = "X-Token", required = false) String token,
                                         @PathVariable String stuCode) {
        try {
            studentService.deleteStudent(stuCode);
            return ApiResult.ok("删除成功", null);
        } catch (Exception e) {
            return ApiResult.fail("删除失败: " + e.getMessage());
        }
    }
}
