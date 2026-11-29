package com.example.demo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.demo.entity.Patient;
import com.example.demo.repository.PatientRepository;

/**
 * 画面・API・Securityをまとめて確かめる結合テスト（ガイド 第7章・第8章）。
 * アプリ全体を起動し、MockMvcで擬似的にHTTPリクエストを送る。
 */
@SpringBootTest
@ActiveProfiles("test") // devのサンプルデータを入れない
class PatientWebTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private PatientRepository repository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity()) // Spring Securityのフィルターを通す
                .build();
        repository.deleteAll();
    }

    // ---------- 認証 ----------

    @Test
    void 未ログインだとログイン画面へリダイレクト() throws Exception {
        mvc.perform(get("/patients"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void ログイン済みなら一覧が見られる() throws Exception {
        repository.save(new Patient("山田太郎", 45));

        mvc.perform(get("/patients").with(user("user")))
                .andExpect(status().isOk())
                .andExpect(view().name("patients/list"))
                .andExpect(content().string(containsString("山田太郎")));
    }

    // ---------- 登録（MVC） ----------

    @Test
    void 正しく入力すると登録されて一覧へ戻る() throws Exception {
        mvc.perform(post("/patients").with(user("user")).with(csrf())
                        .param("name", "佐藤花子").param("age", "30"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patients"));

        assertThat(repository.findAll()).extracting(Patient::getName).containsExactly("佐藤花子");
    }

    @Test
    void 氏名が空なら入力画面に戻りエラーが出る() throws Exception {
        mvc.perform(post("/patients").with(user("user")).with(csrf())
                        .param("name", "").param("age", "30"))
                .andExpect(status().isOk())
                .andExpect(view().name("patients/form"))
                .andExpect(model().attributeHasFieldErrors("form", "name"));

        assertThat(repository.count()).isZero();
    }

    @Test
    void CSRFトークンなしのPOSTは拒否される() throws Exception {
        mvc.perform(post("/patients").with(user("user"))
                        .param("name", "佐藤花子").param("age", "30"))
                .andExpect(status().isForbidden());
    }

    // ---------- 認可 ----------

    @Test
    void 一般ユーザーは削除できない() throws Exception {
        Long id = repository.save(new Patient("山田太郎", 45)).getId();

        mvc.perform(post("/patients/{id}/delete", id).with(user("user").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void 管理者は削除できる() throws Exception {
        Long id = repository.save(new Patient("山田太郎", 45)).getId();

        mvc.perform(post("/patients/{id}/delete", id).with(user("admin").roles("USER", "ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(repository.count()).isZero();
    }

    @Test
    void 管理者ページはADMINだけ() throws Exception {
        mvc.perform(get("/admin").with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(user("admin").roles("USER", "ADMIN")))
                .andExpect(status().isOk());
    }

    // ---------- REST API ----------

    @Test
    void helloはログインなしで呼べる() throws Exception {
        mvc.perform(get("/api/hello").param("name", "山田"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hello, 山田")));
    }

    @Test
    void 患者APIは認証が必要() throws Exception {
        mvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void Basic認証で患者APIを呼べる() throws Exception {
        mvc.perform(post("/api/patients").with(httpBasic("user", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"鈴木一郎\",\"age\":60}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/patients").with(httpBasic("user", "password")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("鈴木一郎")));
    }

    @Test
    void APIの入力エラーは400() throws Exception {
        mvc.perform(post("/api/patients").with(httpBasic("user", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"age\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("name")));
    }

    @Test
    void 存在しない患者は404() throws Exception {
        mvc.perform(get("/api/patients/{id}", 9999).with(httpBasic("user", "password")))
                .andExpect(status().isNotFound());
    }
}
