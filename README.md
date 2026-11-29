# これだけでわかる！Java入門ガイド

Javaの言語仕様からオブジェクト指向、Spring Boot・MVC・Spring Security・DBアクセス・デザインパターンまでを、**読むガイド**と**動くサンプルコード**のセットでまとめたリポジトリです。

- 📘 ガイド本文：[docs/java-guide.md](docs/java-guide.md)
- 🧪 章ごとの素のJavaサンプル：[examples/](examples)
- 🌱 Spring Bootのサンプルアプリ（患者管理）：[app/](app)

## 目次（ガイド本文）

| 章 | 内容 | 対応するサンプル |
| --- | --- | --- |
| 1. Javaとは | 特徴・JVMの仕組み・バージョンの選び方 | — |
| 2. 基本文法 | 変数・制御構文・コレクション・例外 | [examples/ch02_basics](examples/ch02_basics/Basics.java) |
| 3. オブジェクト指向 | クラス・コンストラクタ・継承・具体と抽象・インターフェース | [examples/ch03_oop](examples/ch03_oop/OopDemo.java) |
| 4. 開発環境の作り方 | JDK・IDE・Maven/Gradle・各種設定ファイル | [app/pom.xml](app/pom.xml)・[application.yml](app/src/main/resources/application.yml) |
| 5. Springの全体像 | DI・AOP・主要プロジェクト | [PatientService](app/src/main/java/com/example/demo/service/PatientService.java)（コンストラクタインジェクション） |
| 6. Spring Boot | 自動設定・プロジェクト構成・REST API | [HelloApiController](app/src/main/java/com/example/demo/controller/HelloApiController.java)・[PatientApiController](app/src/main/java/com/example/demo/controller/PatientApiController.java) |
| 7. MVCモデル | 層の責任・リクエストの流れ | [PatientController](app/src/main/java/com/example/demo/controller/PatientController.java)・[templates](app/src/main/resources/templates/patients) |
| 8. Spring Security | 認証・認可・CSRF | [SecurityConfig](app/src/main/java/com/example/demo/config/SecurityConfig.java) |
| 9. DBアクセスとDBA | SQL・JDBC・JPA・MyBatis・トランザクション | [Patient](app/src/main/java/com/example/demo/entity/Patient.java)・[PatientRepository](app/src/main/java/com/example/demo/repository/PatientRepository.java) |
| 10. デザインパターン | Singleton・Factory・Builder・Strategy・Observer・Template Method | [examples/ch10_patterns](examples/ch10_patterns/PatternsDemo.java)・[event/](app/src/main/java/com/example/demo/event) |
| 11. 学習ロードマップ・用語集 | — | — |

## 必要なもの

- JDK 25（Eclipse Temurin 推奨）
- Maven 3.9 以降（IntelliJ IDEA などのIDEに同梱のものでも可）

## 章ごとのサンプルを動かす

JDK 11以降は、`.java` ファイルをコンパイルせずにそのまま実行できます。

```bash
java examples/ch02_basics/Basics.java
java examples/ch03_oop/OopDemo.java
java examples/ch10_patterns/PatternsDemo.java
```

> Windowsで日本語が文字化けする場合は `chcp 65001` を実行してから試してください。

## Spring Bootアプリを動かす

```bash
cd app
mvn spring-boot:run
```

ブラウザで http://localhost:8080 を開き、次のユーザーでログインします（学習用。本番では使わないこと）。

| ユーザー | パスワード | ロール | できること |
| --- | --- | --- | --- |
| `user` | `password` | USER | 一覧・検索・登録 |
| `admin` | `admin` | USER, ADMIN | 上記＋削除・`/admin` ページ |

起動時に `dev` プロファイルでサンプル患者が3件入ります。DBはH2のインメモリなので、停止するとデータは消えます。

### REST API

```bash
# ログイン不要
curl "http://localhost:8080/api/hello?name=山田"

# Basic認証
curl -u user:password http://localhost:8080/api/patients
curl -u user:password -H "Content-Type: application/json" \
     -d '{"name":"鈴木一郎","age":60}' http://localhost:8080/api/patients
```

### テスト

```bash
cd app
mvn test
```

- `PatientServiceTest`：Mockitoを使ったServiceの単体テスト
- `PatientWebTest`：MockMvcで画面・API・認証・認可・CSRFをまとめて確認する結合テスト

## アプリの構成

```
app/src/main/java/com/example/demo/
├── DemoApplication.java        起動クラス
├── controller/                 画面・APIの入口（C）
├── service/                    業務ロジック・トランザクション
├── repository/                 DBアクセス（Spring Data JPA）
├── entity/                     テーブルと対応するクラス
├── dto/                        入力フォーム
├── event/                      Observerパターン（登録イベント）
└── config/                     Spring Security・サンプルデータ
```

## バージョン

2026年11月時点の内容です（Java 25 LTS / Spring Boot 4.1）。
