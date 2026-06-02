package org.example.nowspringboot1.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/my")
public class MyController {
    @RequestMapping("/hello")
    public String hello(Model model) {
        model.addAttribute("title", "欢迎");
        model.addAttribute("userName", "访客");
        model.addAttribute("items", List.of("苹果", "香蕉", "橙子"));
        return "hello";
    }
}
