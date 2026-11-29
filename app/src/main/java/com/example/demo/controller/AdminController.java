package com.example.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理者だけが見られるURL（ガイド 第8章 URL単位の認可）。
 * SecurityConfig で /admin/** を ADMIN ロールに限定している。
 */
@RestController
public class AdminController {

    @GetMapping("/admin")
    public String admin(@AuthenticationPrincipal UserDetails user) {
        return "管理者ページです。ログイン中: " + user.getUsername();
    }
}
