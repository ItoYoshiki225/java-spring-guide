package com.example.demo.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 患者登録イベントの受信側（ガイド 第10章 Observerパターン）。
 * 実システムではメール送信や監査ログ記録などをここに書く。
 */
@Component
public class PatientRegisteredListener {

    private static final Logger log = LoggerFactory.getLogger(PatientRegisteredListener.class);

    @EventListener
    public void on(PatientRegisteredEvent event) {
        log.info("患者が登録されました: id={}, name={}", event.patientId(), event.name());
    }
}
