package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Patient;

/**
 * 患者のRepository（ガイド 第9章 Spring Data JPA）。
 * インターフェースを書くだけで、実装はSpringが自動生成する。
 */
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** メソッド名からSQLを生成：WHERE name LIKE '?%' ORDER BY id */
    List<Patient> findByNameStartingWithOrderById(String prefix);
}
