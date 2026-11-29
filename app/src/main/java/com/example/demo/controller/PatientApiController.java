package com.example.demo.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.PatientForm;
import com.example.demo.entity.Patient;
import com.example.demo.service.PatientService;

import jakarta.validation.Valid;

/**
 * REST API版のController（ガイド 第6章・第7章「MVCとREST APIの違い」）。
 * 画面版と同じServiceを使い、戻り値をJSONで返す。
 */
@RestController
@RequestMapping("/api/patients")
public class PatientApiController {

    /** APIで返す形。Entityをそのまま返さずDTOに詰め替える。 */
    public record PatientResponse(Long id, String name, Integer age) {
        static PatientResponse from(Patient p) {
            return new PatientResponse(p.getId(), p.getName(), p.getAge());
        }
    }

    private final PatientService patientService;

    public PatientApiController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<PatientResponse> list() {
        return patientService.findAll().stream().map(PatientResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PatientResponse get(@PathVariable Long id) {
        return PatientResponse.from(patientService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PatientResponse> create(@Valid @RequestBody PatientForm form) {
        Patient saved = patientService.register(form);
        return ResponseEntity.created(URI.create("/api/patients/" + saved.getId()))
                .body(PatientResponse.from(saved));
    }
}
