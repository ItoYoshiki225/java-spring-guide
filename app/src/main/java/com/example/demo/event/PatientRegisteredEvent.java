package com.example.demo.event;

/**
 * 患者登録イベント（ガイド 第10章 Observerパターン）。
 * 発行側（Service）は、誰が受け取るかを知らない。
 */
public record PatientRegisteredEvent(Long patientId, String name) {
}
