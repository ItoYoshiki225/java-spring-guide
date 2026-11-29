package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 患者テーブルに対応するEntity（ガイド 第9章 JPA）。
 * <p>
 * フィールドは private にし、変更はメソッド経由にする（ガイド 第3章 カプセル化）。
 */
@Entity
@Table(name = "patient")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    private Integer age;

    /** JPA用の引数なしコンストラクタ（必須）。アプリからは使わせないので protected。 */
    protected Patient() {
    }

    /** アプリから使うコンストラクタ。不正な値ではオブジェクトを作らせない（ガイド 第3章 コンストラクタ）。 */
    public Patient(String name, Integer age) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("氏名は必須です");
        }
        this.name = name;
        changeAge(age);
    }

    public void changeAge(Integer age) {
        if (age != null && age < 0) {
            throw new IllegalArgumentException("年齢は0以上です");
        }
        this.age = age;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }
}
