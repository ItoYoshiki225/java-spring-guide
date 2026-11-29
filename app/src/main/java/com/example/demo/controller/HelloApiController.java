package com.example.demo.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 最小のREST API（ガイド 第6章）。ログインなしで呼べる。
 * GET /api/hello?name=山田 → {"message":"Hello, 山田"}
 */
@RestController
@RequestMapping("/api/hello")
public class HelloApiController {

    @GetMapping
    public Map<String, String> hello(@RequestParam(defaultValue = "World") String name) {
        return Map.of("message", "Hello, " + name);
    }
}
