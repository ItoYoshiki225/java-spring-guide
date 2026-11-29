package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dto.PatientForm;
import com.example.demo.service.PatientService;

import jakarta.validation.Valid;

/**
 * 画面のController（ガイド 第7章 MVC）。
 * 役割は「リクエストを受け取り、Serviceに処理を任せ、Modelに結果を詰めてView名を返す」ことだけ。
 */
@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    /** 一覧表示（?q=山 で名前の前方一致検索）。 */
    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        var patients = (q == null || q.isBlank())
                ? patientService.findAll()
                : patientService.searchByNamePrefix(q);
        model.addAttribute("patients", patients);   // Modelに詰める
        model.addAttribute("q", q);
        return "patients/list";                       // templates/patients/list.html を表示
    }

    /** 登録画面。 */
    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("form", new PatientForm());
        return "patients/form";
    }

    /** 登録処理。 */
    @PostMapping
    public String create(@Valid @ModelAttribute("form") PatientForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "patients/form";                   // エラーなら入力画面に戻す
        }
        patientService.register(form);
        return "redirect:/patients";                  // PRGパターン：二重送信を防ぐ
    }

    /** 削除（ServiceのPreAuthorizeでADMINのみ許可）。 */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        patientService.delete(id);
        return "redirect:/patients";
    }
}
