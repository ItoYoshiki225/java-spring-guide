package com.example.demo.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.PatientForm;
import com.example.demo.entity.Patient;
import com.example.demo.event.PatientRegisteredEvent;
import com.example.demo.repository.PatientRepository;

/**
 * 業務ロジック層（ガイド 第7章・第9章）。
 * <ul>
 *   <li>依存する部品はコンストラクタで受け取る（DI：ガイド 第5章）</li>
 *   <li>トランザクション境界はServiceに置く（ガイド 第9章）</li>
 *   <li>HTTPや画面の都合（HttpServletRequest等）はここに持ち込まない</li>
 * </ul>
 */
@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final ApplicationEventPublisher publisher;

    public PatientService(PatientRepository patientRepository, ApplicationEventPublisher publisher) {
        this.patientRepository = patientRepository;
        this.publisher = publisher;
    }

    @Transactional(readOnly = true)
    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Patient> searchByNamePrefix(String prefix) {
        return patientRepository.findByNameStartingWithOrderById(prefix);
    }

    @Transactional(readOnly = true)
    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("患者が見つかりません: id=" + id));
    }

    @Transactional
    public Patient register(PatientForm form) {
        Patient saved = patientRepository.save(new Patient(form.getName(), form.getAge()));
        publisher.publishEvent(new PatientRegisteredEvent(saved.getId(), saved.getName()));
        return saved;
    }

    /** 削除は管理者のみ（ガイド 第8章 メソッド単位の認可）。 */
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id) {
        patientRepository.deleteById(id);
    }
}
