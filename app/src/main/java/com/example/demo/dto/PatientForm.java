package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登録画面・APIの入力（ガイド 第7章）。
 * <p>
 * 画面のフォーム（Thymeleafの th:field）は getter / setter 経由で値を読み書きするため、
 * ここでは record ではなく従来型のクラスにしている。
 */
public class PatientForm {

    @NotBlank(message = "氏名は必須です")
    @Size(max = 100, message = "氏名は100文字以内です")
    private String name;

    @Min(value = 0, message = "年齢は0以上です")
    @Max(value = 150, message = "年齢は150以下です")
    private Integer age;

    /** フォーム・JSON変換用の引数なしコンストラクタ。 */
    public PatientForm() {
    }

    public PatientForm(String name, Integer age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}
