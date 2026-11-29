package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** トップページ（/）は患者一覧へリダイレクトする。 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/patients";
    }
}
