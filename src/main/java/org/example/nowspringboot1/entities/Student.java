package org.example.nowspringboot1.entities;

import org.example.nowspringboot1.annotation.NumberRange;
import org.example.nowspringboot1.annotation.StringLength;

public class Student {
    @StringLength(min = 11, max = 11, message = "学号必须为11位")
    private String stuCode;

    private String stuName;

    private Integer majorId;

    private String majorName; // 用于联表查询展示，不映射数据库列

    @NumberRange(min = 17, max = 25, message = "年龄必须在17-25之间")
    private int stuAge;

    private String phone;

    //默认是user
    private String role = "user"; // 角色：admin / user

    public String getStuCode() { return stuCode; }
    public void setStuCode(String stuCode) { this.stuCode = stuCode; }

    public String getStuName() { return stuName; }
    public void setStuName(String stuName) { this.stuName = stuName; }

    public Integer getMajorId() { return majorId; }
    public void setMajorId(Integer majorId) { this.majorId = majorId; }

    public String getMajorName() { return majorName; }
    public void setMajorName(String majorName) { this.majorName = majorName; }

    public int getStuAge() { return stuAge; }
    public void setStuAge(int stuAge) { this.stuAge = stuAge; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
