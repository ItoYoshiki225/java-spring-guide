package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Patient;
import com.example.demo.repository.PatientRepository;

/**
 * 起動時にサンプルデータを入れる（devプロファイルのときだけ）。
 * プロファイルの切り替えはガイド 第4章「application.ymlとプロファイル」を参照。
 */
@Component
@Profile("dev")
public class SampleDataLoader implements CommandLineRunner {

    private final PatientRepository patientRepository;

    public SampleDataLoader(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public void run(String... args) {
        if (patientRepository.count() == 0) {
            patientRepository.save(new Patient("山田太郎", 45));
            patientRepository.save(new Patient("山本花子", 32));
            patientRepository.save(new Patient("佐藤一郎", 78));
        }
    }
}
