package com.example.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.example.demo.dto.PatientForm;
import com.example.demo.entity.Patient;
import com.example.demo.event.PatientRegisteredEvent;
import com.example.demo.repository.PatientRepository;

/**
 * Serviceの単体テスト。
 * DIのおかげで、本物のDBの代わりにモック（偽物）のRepositoryを渡してテストできる（ガイド 第5章）。
 */
class PatientServiceTest {

    private PatientRepository repository;
    private ApplicationEventPublisher publisher;
    private PatientService service;

    @BeforeEach
    void setUp() {
        repository = mock(PatientRepository.class);
        publisher = mock(ApplicationEventPublisher.class);
        service = new PatientService(repository, publisher); // コンストラクタで部品を渡す
    }

    @Test
    void 登録すると保存されイベントが発行される() {
        when(repository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        Patient saved = service.register(new PatientForm("山田太郎", 45));

        assertThat(saved.getName()).isEqualTo("山田太郎");
        assertThat(saved.getAge()).isEqualTo(45);
        verify(repository).save(any(Patient.class));
        verify(publisher).publishEvent(any(PatientRegisteredEvent.class));
    }

    @Test
    void 存在しないIDは例外になる() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void 氏名が空の患者は作れない() {
        assertThatThrownBy(() -> new Patient(" ", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("氏名は必須です");
    }

    @Test
    void 年齢がマイナスの患者は作れない() {
        assertThatThrownBy(() -> new Patient("山田太郎", -1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
