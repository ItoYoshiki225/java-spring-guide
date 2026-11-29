# これだけでわかる！Java入門ガイド

最終更新：2026-11-29　／　サンプルコード一式はリポジトリの [`app/`](../app) にあります。

## はじめに

このガイドは「Javaの言語 → オブジェクト指向 → 環境構築 → Spring Boot → MVC → Security → DB → デザインパターン」の順に読むと、業務Javaの全体像が一本の線でつながるように構成しています。各章にそのまま動かせる最小サンプルを載せています。

| 章 | ここでわかること | 現場での位置づけ |
| --- | --- | --- |
| Javaとは | 言語の特徴・JVMの仕組み | 全ての土台 |
| 基本文法 | 変数・制御構文・コレクション・例外 | 毎日書くコード |
| オブジェクト指向 | クラス・継承・インターフェース | 設計の考え方 |
| 開発環境 | JDK・IDE・Maven/Gradle | 初日にやる作業 |
| Spring全体像 | DI・AOP・主要プロジェクト | フレームワークの地図 |
| Spring Boot | 自動設定・REST API | 業務アプリの骨格 |
| MVCモデル | 層の分け方とリクエストの流れ | 詳細設計の基本単位 |
| Spring Security | 認証・認可 | ログイン・権限制御 |
| DBアクセス | JDBC・JPA・MyBatis・トランザクション | データ永続化 |
| デザインパターン | よく使う6パターン | 保守しやすいコード |

読み方のコツ：サンプルは「1つ前の章の知識だけで読める」ように並べています。わからない用語は最後の用語集を引いてください。

## 1. Javaとは

Javaは「一度書けばどこでも動く（Write Once, Run Anywhere）」を目指して作られた、静的型付けのオブジェクト指向言語です。1995年にSun Microsystemsが公開し、現在はOracleとOpenJDKコミュニティが開発しています。金融・医療・行政などの業務システムで今も最も使われる言語のひとつです。

### 動く仕組み（JVM）

1. `.java`（ソースコード）を書く
2. `javac` コマンドで `.class`（バイトコード）にコンパイルする
3. JVM（Java仮想マシン）がバイトコードを読み込み、OSに合わせて実行する
4. よく実行される処理はJITコンパイラが機械語に変換して高速化する

JVMがOSの違いを吸収するので、Windowsで作った `.class` がそのままLinuxサーバーで動きます。

| 用語 | 意味 |
| --- | --- |
| JDK | 開発キット。コンパイラ（javac）＋実行環境。開発者はこれを入れる |
| JRE | 実行環境。JVM＋標準ライブラリ（現在はJDKに含まれる） |
| JVM | バイトコードを実行する仮想マシン |
| GC | ガベージコレクション。使わなくなったメモリを自動で解放する |
| LTS | 長期サポート版。業務ではこれを選ぶ（8 / 11 / 17 / 21 / 25） |

### 特徴

- **静的型付け**：変数の型をコンパイル時にチェック。大規模開発でバグを早く見つけられる
- **オブジェクト指向**：データと処理をクラスにまとめ、部品として再利用できる
- **メモリ自動管理**：GCがあるためC言語のようなメモリ解放忘れが起きにくい
- **標準ライブラリとエコシステムが巨大**：Spring、Hibernate、JUnitなど、業務で必要なものがだいたい揃う
- **後方互換性が高い**：古いコードが新しいJDKでも動きやすく、長期保守に向く

### できること

| 用途 | 代表的な技術 |
| --- | --- |
| Webアプリ・APIサーバー | Spring Boot、Jakarta EE |
| バッチ処理 | Spring Batch |
| Androidアプリ | Android SDK（現在はKotlinが主流） |
| 大規模データ処理 | Apache Kafka、Hadoop、Spark |
| デスクトップアプリ | JavaFX、Swing |

### バージョンの選び方（2026年11月時点）

新規開発なら **Java 25（LTS）** を選びます。Java 25は2025年9月に出たLTSで、次のLTSは2027年9月のJava 29の予定です。既存案件は17、21が多く、Spring Boot 4系の最低要件はJava 17です。参考：[Oracle Java SE Support Roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)

## 2. Javaの基本文法

Javaのプログラムは必ずクラスの中に書き、`main` メソッドから実行が始まります。

### Hello World

```java
// ファイル名はクラス名と同じ Hello.java にする
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, Java!");
    }
}
```

```
$ javac Hello.java   # コンパイル → Hello.class ができる
$ java Hello         # 実行
Hello, Java!
```

### 変数と型

| 分類 | 型 | 例 | メモ |
| --- | --- | --- | --- |
| 整数 | `int` / `long` | `int age = 30;` | longは大きい数（IDなど） |
| 小数 | `double` | `double rate = 0.1;` | 金額は誤差が出るので `BigDecimal` を使う |
| 真偽値 | `boolean` | `boolean ok = true;` | true / false |
| 文字 | `char` | `char c = 'A';` | 1文字 |
| 文字列 | `String` | `String name = "山田";` | 参照型。比較は `equals()` |
| 型推論 | `var` | `var list = new ArrayList<String>();` | Java 10以降。ローカル変数のみ |

注意：文字列を `==` で比べると「同じオブジェクトか」を比較してしまいます。中身の比較は必ず `"abc".equals(s)` を使います。

### 制御構文

```java
int score = 85;

// if文
if (score >= 80) {
    System.out.println("合格");
} else {
    System.out.println("不合格");
}

// switch式（Java 14以降）
String rank = switch (score / 10) {
    case 10, 9 -> "A";
    case 8     -> "B";
    default    -> "C";
};

// for文 / 拡張for文
for (int i = 0; i < 3; i++) {
    System.out.println(i);
}
for (String s : List.of("a", "b")) {
    System.out.println(s);
}
```

### メソッド

```java
public class Calc {
    // 戻り値の型 メソッド名(引数)
    public static int add(int a, int b) {
        return a + b;
    }
}
// 呼び出し：int sum = Calc.add(1, 2);  // 3
```

### コレクション（List / Set / Map）

| 型 | 特徴 | よく使う実装 |
| --- | --- | --- |
| `List` | 順番あり・重複OK | `ArrayList` |
| `Set` | 重複なし | `HashSet` |
| `Map` | キーと値のペア | `HashMap` |

```java
List<String> names = new ArrayList<>();
names.add("佐藤");
names.add("鈴木");

Map<String, Integer> stock = new HashMap<>();
stock.put("apple", 10);
int n = stock.get("apple"); // 10

// Stream API：絞り込みや変換を宮言的に書ける
List<String> result = names.stream()
        .filter(s -> s.startsWith("佐"))
        .map(s -> s + "さん")
        .toList(); // [佐藤さん]
```

### 例外処理

エラーは「例外（Exception）」として投げられ、`try-catch` で受け止めます。

```java
try {
    int x = Integer.parseInt("abc"); // 数値にできない
} catch (NumberFormatException e) {
    System.out.println("数値変換エラー: " + e.getMessage());
} finally {
    System.out.println("必ず実行される");
}

// ファイルやDB接続は try-with-resources で自動クローズ
try (var reader = Files.newBufferedReader(Path.of("a.txt"))) {
    System.out.println(reader.readLine());
} catch (IOException e) {
    e.printStackTrace();
}
```

| 種類 | 例 | 扱い |
| --- | --- | --- |
| チェック例外 | `IOException`、`SQLException` | catchか throws が必須 |
| 非チェック例外 | `NullPointerException`、`IllegalArgumentException` | 任意。プログラムの不具合を示す |

## 3. オブジェクト指向

オブジェクト指向は「データ（状態）とそれを扱う処理（振る舞い）を一つの部品＝クラスにまとめる」考え方です。クラスは設計図、そこから `new` で作った実体がインスタンス（オブジェクト）です。

### オブジェクト指向とは

オブジェクト指向は、システムを「モノ（オブジェクト）同士のやり取り」として組み立てる設計の考え方です。それ以前の手続き型（C言語など）は「処理の順番」を中心に書くため、規模が大きくなるとどのデータを誰が変更しているか追えなくなりました。

たとえば病院のシステムなら、現実の登場人物やモノをそのままクラスにします。

| 現実のモノ | クラス | 持つデータ（フィールド） | できること（メソッド） |
| --- | --- | --- | --- |
| 患者 | `Patient` | ID、氏名、年齢 | 受付する、情報を更新する |
| 医師 | `Doctor` | ID、氏名、診療科 | 診察する、処方する |
| カルテ | `MedicalRecord` | 診療日、病名、所見 | 追記する、印刷する |

メリットは3つです。

- **変更に強い**：患者の仕様が変わったら `Patient` だけ直せばよい
- **再利用できる**：一度作ったクラスを別の画面や別システムでも使える
- **分業しやすい**：クラス単位で担当を割り振り、テストもクラス単位でできる

クラスとインスタンスの関係は「たい焼きの型とたい焼き」です。型（クラス）は1つでも、そこから中身の違うたい焼き（山田さんの `Patient`、佐藤さんの `Patient`）をいくつでも作れます。

### 三大要素

| 要素 | 一言でいうと | Javaでの書き方 |
| --- | --- | --- |
| カプセル化 | 中身を隠し、決まった入口だけ公開する | `private` フィールド＋ `public` メソッド |
| 継承 | 既存クラスを引き継いで拡張する | `class B extends A` |
| ポリモーフィズム（多態性） | 同じ呼び出しで、中身に応じた動きをする | インターフェース＋ `@Override` |

### クラスとカプセル化

```java
public class Patient {
    // フィールド（外から直接触らせない）
    private final String id;
    private String name;
    private int age;

    // コンストラクタ：new のときに呼ばれる
    public Patient(String id, String name, int age) {
        this.id = id;
        this.name = name;
        setAge(age);
    }

    // getter / setter：入口で入力チェックできるのがカプセル化の利点
    public void setAge(int age) {
        if (age < 0) throw new IllegalArgumentException("年齢は0以上");
        this.age = age;
    }
    public int getAge() { return age; }
    public String getName() { return name; }
}

Patient p = new Patient("P001", "山田太郎", 45);
```

データを運ぶだけの不変クラスなら、Java 16以降の `record` で短く書けます。getter・`equals`・`toString` が自動で作られます。

```java
public record PatientDto(String id, String name, int age) {}
// 使うとき：dto.name()
```

### コンストラクタ

コンストラクタは、`new` でインスタンスを作る瞬間に1回だけ呼ばれる「初期化用の特別なメソッド」です。完成品を作る前に必要な値を受け取り、不正な状態のオブジェクトを作らせないのが役目です。

| ルール | 内容 |
| --- | --- |
| 名前 | クラス名と同じにする |
| 戻り値 | 書かない（`void` も付けない） |
| 省略した場合 | 引数なしの「デフォルトコンストラクタ」が自動で作られる |
| オーバーロード | 引数の異なるコンストラクタを複数定義できる |
| `this(...)` | 同じクラスの別コンストラクタを呼ぶ |
| `super(...)` | 親クラスのコンストラクタを呼ぶ（先頭で呼ぶのが基本） |

```java
public class Reservation {
    private final String patientId;
    private final LocalDate date;
    private final String department;

    // ① 全部指定するコンストラクタ
    public Reservation(String patientId, LocalDate date, String department) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("患者IDは必須です");
        }
        this.patientId = patientId;   // this = 自分自身のフィールド
        this.date = date;
        this.department = department;
    }

    // ② オーバーロード：診療科を省略したら「内科」
    public Reservation(String patientId, LocalDate date) {
        this(patientId, date, "内科"); // ①を呼ぶ
    }
}

var r1 = new Reservation("P001", LocalDate.of(2026, 12, 1), "外科");
var r2 = new Reservation("P002", LocalDate.of(2026, 12, 2)); // 内科
// new Reservation("", ...) は例外 → 不正な予約はそもそも作れない
```

Springでは、依存する部品をコンストラクタの引数で受け取る「コンストラクタインジェクション」が標準です（第5章で解説）。

### 継承

```java
public class Employee {
    protected String name;
    public Employee(String name) { this.name = name; }
    public int salary() { return 300_000; }
}

public class Manager extends Employee {
    public Manager(String name) { super(name); } // 親のコンストラクタを呼ぶ

    @Override // 親のメソッドを上書き
    public int salary() { return super.salary() + 100_000; }
}
```

現場の原則：継承は「is-a関係（ManagerはEmployeeである）」のときだけ使います。共通処理を使い回したいだけなら、継承より別クラスを持たせる（委譲）方が安全です。

### 具体と抽象

抽象化とは、複数の具体的なものから「共通点だけを取り出して、細かい違いを捨てること」です。「クレカ、現金、QRコード」は具体、「支払い方法」は抽象です。使う側が抽象だけを知っていれば、具体が増えても使う側のコードは変わりません。

| レベル | 例 | Javaでの表現 |
| --- | --- | --- |
| 抽象（何ができるか） | 支払い方法 | `interface` / `abstract class` |
| 具体（どうやるか） | クレカ、現金、QRコード | 通常の `class` |

Javaには抽象を表す方法が2つあります。

|  | インターフェース | 抽象クラス |
| --- | --- | --- |
| 意味 | 「これができる」という約束だけ | 共通処理を持った「未完成の親」 |
| フィールド | 定数のみ | 持てる |
| コンストラクタ | なし | あり（子から `super` で呼ぶ） |
| 実装できる数 | 複数 `implements A, B` | 1つだけ `extends` |
| 使いどころ | 部品の差し替え（Service、Repository） | 処理の流れは同じで一部だけ違うとき |

```java
// 抽象クラス：共通の流れを持ち、違う部分だけ子に任せる
public abstract class Payment {
    protected final int amount;

    protected Payment(int amount) { this.amount = amount; }

    // 共通処理（具体）
    public void pay() {
        System.out.println(amount + "円の支払いを開始");
        doPay();              // ここだけ子クラスごとに違う
        System.out.println("支払い完了");
    }

    // 抽象メソッド：中身を書かない（子クラスが必ず実装する）
    protected abstract void doPay();
}

public class CreditCardPayment extends Payment {
    public CreditCardPayment(int amount) { super(amount); }
    @Override protected void doPay() { System.out.println("カード会社に問い合わせ"); }
}

public class CashPayment extends Payment {
    public CashPayment(int amount) { super(amount); }
    @Override protected void doPay() { System.out.println("お釣りを計算"); }
}

Payment p = new CreditCardPayment(3000); // 変数の型は抽象、中身は具体
p.pay();
// new Payment(3000) はコンパイルエラー：抽象クラスは直接 new できない
```

設計のコツは「変数・引数・戻り値の型は抽象で受ける」ことです。`ArrayList<String> list` ではなく `List<String> list` と書くのも同じ理由です。

### インターフェースとポリモーフィズム

インターフェースは「このメソッドを持っていること」という約束だけを定義します。Springではこの仕組みを前提に部品を差し替えます。

```java
public interface Notifier {
    void send(String message);
}

public class MailNotifier implements Notifier {
    @Override
    public void send(String message) { System.out.println("メール: " + message); }
}

public class SlackNotifier implements Notifier {
    @Override
    public void send(String message) { System.out.println("Slack: " + message); }
}

// 呼び出し側は Notifier としか知らない → 実装を差し替えても変更不要
List<Notifier> notifiers = List.of(new MailNotifier(), new SlackNotifier());
for (Notifier n : notifiers) {
    n.send("検査結果が登録されました");
}
```

### アクセス修飾子

| 修飾子 | 見える範囲 |
| --- | --- |
| `public` | どこからでも |
| `protected` | 同じパッケージ＋サブクラス |
| （なし） | 同じパッケージのみ |
| `private` | そのクラスの中だけ |

## 4. 開発環境の作り方

JDK 25・IntelliJ IDEA（またはVS Code）・Mavenの3点を入れ、Spring Initializrで雛形を作れば、約30分でSpring Bootアプリが動きます。

### 必要なもの

| ツール | 役割 | おすすめ |
| --- | --- | --- |
| JDK | コンパイル・実行 | Eclipse Temurin 25（無償のOpenJDKビルド） |
| IDE | コードの編集・デバッグ | IntelliJ IDEA または VS Code＋Extension Pack for Java |
| ビルドツール | ライブラリ管理・ビルド | Maven（業務で多い）/ Gradle |
| DB | データ保存 | PostgreSQL、MySQL（学習ならH2でも可） |
| Git | バージョン管理 | Git＋GitHub |

### 手順

1. **JDKをインストールする**
   - Windows：`winget install EclipseAdoptium.Temurin.25.JDK`
   - Mac：`brew install --cask temurin@25`
   - 複数バージョンを使い分けるなら SDKMAN!（Mac/Linux）が便利：`sdk install java 25-tem`
2. **インストールを確認する**：ターミナルで `java -version` と `javac -version` を実行し、25が表示されればOK
3. **環境変数 `JAVA_HOME` を設定する**：JDKのインストール先を指定（インストーラーが自動設定することも多い）
4. **IDEを入れる**：IntelliJ IDEAを入れ、Project Structure → SDK でJDK 25を選ぶ
5. **Spring Initializrで雛形を作る**：[start.spring.io](https://start.spring.io/) で下表のように選んで「GENERATE」を押し、zipを展開
6. **IDEで開いて実行する**：展開したフォルダを開き、`DemoApplication` の `main` を実行。または `./mvnw spring-boot:run`
7. **動作確認**：ブラウザで `http://localhost:8080` を開く

| Spring Initializrの項目 | 選ぶ値 |
| --- | --- |
| Project | Maven |
| Language | Java |
| Spring Boot | 最新の安定版（SNAPSHOT/Mでないもの） |
| Group / Artifact | `com.example` / `demo` |
| Packaging | Jar |
| Java | 25 |
| Dependencies | Spring Web、Thymeleaf、Spring Data JPA、H2 Database、Spring Security、Validation、Lombok |

### Mavenの `pom.xml`（抜粋）

Mavenは `pom.xml` に書いたライブラリを自動でダウンロードします。

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version><!-- Initializrが最新版を入れる --></version>
</parent>

<properties>
    <java.version>25</java.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
</dependencies>
```

### よく使うコマンド

| やりたいこと | Maven | Gradle |
| --- | --- | --- |
| アプリ起動 | `./mvnw spring-boot:run` | `./gradlew bootRun` |
| テスト実行 | `./mvnw test` | `./gradlew test` |
| jar作成 | `./mvnw package` | `./gradlew build` |
| jar実行 | `java -jar target/demo-0.0.1-SNAPSHOT.jar` | `java -jar build/libs/demo-0.0.1-SNAPSHOT.jar` |

### 各種設定ファイルの説明

Spring Bootプロジェクトの設定ファイルは「ビルドの設定」と「アプリ実行時の設定」の2種類に分かれます。

| ファイル | 種類 | 役割 | Gitに入れる？ |
| --- | --- | --- | --- |
| `pom.xml` | ビルド（Maven） | 依存ライブラリ、Javaバージョン、プラグイン | 入れる |
| `build.gradle` / `settings.gradle` | ビルド（Gradle） | pom.xmlと同じ役割をGroovy/Kotlinで書く | 入れる |
| `mvnw` / `mvnw.cmd` / `.mvn/` | ビルド | Maven Wrapper。Maven未インストールでも同じ版でビルドできる | 入れる |
| `~/.m2/settings.xml` | ビルド（個人） | 社内リポジトリの認証情報、プロキシ設定 | 入れない（PCごと） |
| `application.yml` / `application.properties` | 実行時 | ポート、DB接続、ログレベル、独自設定値 | 入れる（秘密情報は除く） |
| `application-{プロファイル}.yml` | 実行時 | 環境別の上書き（dev / stg / prod） | 入れる |
| `logback-spring.xml` | 実行時 | ログの出力先・形式・ローテーション | 入れる |
| `schema.sql` / `data.sql` / `db/migration/V1__*.sql` | 実行時 | テーブル作成・初期データ（後者はFlyway） | 入れる |
| `.gitignore` | 開発 | `target/`、`.idea/`、`.env` などをGit管理外にする | 入れる |

#### pom.xmlの中身（要素ごとの意味）

Mavenは「どのライブラリのどの版を使うか」「どうビルドするか」を `pom.xml`（Project Object Model）に書きます。ライブラリは「groupId : artifactId : version」の3つで一意に決まり、Maven Centralから `~/.m2/repository` に自動ダウンロードされます。

```xml
<project>
    <modelVersion>4.0.0</modelVersion>

    <!-- ① 親。Spring Bootが推奨する各ライブラリの版をまとめて継承する -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.x.x</version>
    </parent>

    <!-- ② 自分のプロジェクトの名前 -->
    <groupId>com.example</groupId>      <!-- 組織名（ドメインを逆にしたもの） -->
    <artifactId>demo</artifactId>       <!-- 成果物名 → demo-0.0.1-SNAPSHOT.jar -->
    <version>0.0.1-SNAPSHOT</version>  <!-- SNAPSHOT = 開発中版 -->
    <packaging>jar</packaging>

    <!-- ③ 変数。Javaのバージョンや独自に固定したい版 -->
    <properties>
        <java.version>25</java.version>
    </properties>

    <!-- ④ 使うライブラリ。versionは親が管理するので書かないのが基本 -->
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>  <!-- 実行時だけ必要 -->
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>     <!-- テスト時だけ。jarには含まれない -->
        </dependency>
    </dependencies>

    <!-- ⑤ ビルド方法。実行可能jarを作るプラグイン -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

| scope | コンパイル時 | テスト時 | 実行時（jarに含む） | 例 |
| --- | --- | --- | --- | --- |
| `compile`（省略時） | ○ | ○ | ○ | spring-boot-starter-web |
| `runtime` | × | ○ | ○ | JDBCドライバ |
| `test` | × | ○ | × | JUnit、Mockito |
| `provided` | ○ | ○ | × | サーバー側が用意するもの（外部TomcatのServlet API） |

Mavenのビルドは「ライフサイクル」という順番で進み、後ろのフェーズを指定すると前のフェーズも全部実行されます。

1. `validate`：pom.xmlの妥当性チェック
2. `compile`：`src/main/java` をコンパイル
3. `test`：`src/test/java` のテストを実行
4. `package`：jarを `target/` に作成
5. `install`：jarをローカルの `~/.m2` に登録（他プロジェクトから使うとき）
6. `deploy`：社内リポジトリ（Nexus、GitHub Packagesなど）に登録

テストを飛ばしたいときは `./mvnw package -DskipTests`、依存関係の一覧を見るときは `./mvnw dependency:tree` を使います。

#### build.gradle（Gradleを使う場合）

同じ内容をGradleで書くとこうなります。XMLより短く、ビルドが速いのが特徴です。

```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '4.x.x'
    id 'io.spring.dependency-management' version '1.x.x'
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'

java {
    toolchain { languageVersion = JavaLanguageVersion.of(25) }
}

repositories { mavenCentral() }

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'   // = compile
    runtimeOnly 'org.postgresql:postgresql'                             // = runtime
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test' // = test
}
```

#### application.ymlとプロファイル

`application.yml` はアプリの動きを外から変えるためのファイルです。`.properties` 形式でも同じことが書けます（`server.port=8080`）。環境ごとに違う値はプロファイルで上書きします。

```yaml
# application.yml（全環境共通）
spring:
  profiles:
    active: dev            # 何も指定しなければdevで動く
  application:
    name: demo

app:                       # 独自の設定値も書ける
  mail:
    from: noreply@example.com
---
# application-dev.yml（開発）
spring:
  datasource:
    url: jdbc:h2:mem:testdb
---
# application-prod.yml（本番）
spring:
  datasource:
    url: jdbc:postgresql://prod-db:5432/demo
    password: ${DB_PASSWORD}   # 秘密情報は環境変数で渡す
```

本番で起動するときは `java -jar demo.jar --spring.profiles.active=prod` または環境変数 `SPRING_PROFILES_ACTIVE=prod` を指定します。設定値は「コマンドライン引数 > 環境変数 > application-prod.yml > application.yml」の優先順で効きます。

独自の設定値はクラスにまとめて読み込めます。

```java
@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(String from) {}

// 起動クラスに @ConfigurationPropertiesScan を付ければ、他のBeanに注入できる
```

#### logback-spring.xml（ログ設定）

ログレベルだけなら `application.yml` の `logging.level` で十分です。ファイル出力や日次ローテーションが必要なら `src/main/resources/logback-spring.xml` を置きます。

```xml
<configuration>
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/app-%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>  <!-- 30日分保持 -->
        </rollingPolicy>
        <encoder><pattern>%d %-5level [%thread] %logger - %msg%n</pattern></encoder>
    </appender>
    <root level="INFO"><appender-ref ref="FILE"/></root>
</configuration>
```

#### \~/.m2/settings.xml（現場でよく詰まるところ）

社内ネットワークで依存ライブラリがダウンロードできないときは、ほとんどがこのファイルのプロキシかミラー設定が原因です。プロジェクトではなく各自のPCに置くため、パスワードを書いてもGitには入りません。

```xml
<settings>
    <proxies>
        <proxy>
            <id>corp</id><active>true</active><protocol>http</protocol>
            <host>proxy.example.co.jp</host><port>8080</port>
        </proxy>
    </proxies>
    <mirrors>
        <mirror>
            <id>nexus</id><mirrorOf>*</mirrorOf>
            <url>https://nexus.example.co.jp/repository/maven-public/</url>
        </mirror>
    </mirrors>
</settings>
```

## 5. フレームワークとSpringの全体像

フレームワークとは、アプリの「骨組み」を提供し、開発者は業務ロジックだけを埋めればよい状態にしてくれる土台です。ライブラリは「自分が呼ぶ部品」、フレームワークは「自分のコードを呼んでくれる仕組み」という違いがあります（制御の反転＝IoC）。

Javaの業務開発では **Spring** が事実上の標準です。

### Springファミリーの地図

| プロジェクト | 役割 |
| --- | --- |
| Spring Framework | 土台。DIコンテナ、AOP、Spring MVC、トランザクション管理 |
| Spring Boot | Springを「設定なしですぐ動かす」ための仕組み。組込みTomcat、自動設定 |
| Spring MVC | Web画面・REST APIを作る（Spring Frameworkの一部） |
| Spring Security | 認証（ログイン）・認可（権限）・CSRF対策 |
| Spring Data JPA | RepositoryインターフェースだけでDB操作できる |
| Spring Batch | 大量データのバッチ処理 |
| Spring Cloud | マイクロサービス向け（設定サーバー、APIゲートウェイなど） |
| Spring Boot Actuator | ヘルスチェック・メトリクスの公開（運用監視） |

### DI（依存性の注入）

DIは「使う部品を自分で `new` せず、外（Spring）から渡してもらう」仕組みです。Springが管理する部品を **Bean** と呼びます。

```java
// ❌ DIなし：部品を直接 new → 差し替えもテストもしにくい
public class OrderService {
    private final MailNotifier notifier = new MailNotifier();
}

// ✅ DIあり：コンストラクタで受け取る（コンストラクタインジェクション）
@Service
public class OrderService {
    private final Notifier notifier; // 型は抽象（インターフェース）

    public OrderService(Notifier notifier) { // Springが自動で渡してくれる
        this.notifier = notifier;
    }
}

@Component
public class MailNotifier implements Notifier { ... }
```

| アノテーション | 意味 |
| --- | --- |
| `@Component` | SpringにBeanとして登録する（汎用） |
| `@Controller` / `@RestController` | 画面 / APIの入口 |
| `@Service` | 業務ロジック |
| `@Repository` | DBアクセス |
| `@Configuration` ＋ `@Bean` | 自分で生成方法を書いてBeanを登録する |
| `@Autowired` | 注入してほしい場所の印（コンストラクタが1つなら省略可） |

DIの利点：テストでは本物のメール送信の代わりにモックを渡せます。また、部品の生成順序やシングルトン管理をSpringが引き受けます。

### AOP（アスペクト指向）

AOPは、ログ出力・トランザクション・権限チェックのように「あちこちのメソッドに共通する処理（横断的関心事）」を、本体のコードに書かずに差し込む仕組みです。`@Transactional` もAOPで実現されています。

```java
@Aspect
@Component
public class ExecutionTimeLogger {
    // service パッケージの全メソッドに差し込む
    @Around("execution(* com.example.demo.service..*(..))")
    public Object log(ProceedingJoinPoint jp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = jp.proceed(); // 本来のメソッドを実行
        System.out.println(jp.getSignature() + " : " + (System.currentTimeMillis() - start) + "ms");
        return result;
    }
}
```

## 6. Spring Boot

Spring Bootは、Springで必要だった大量のXML設定やサーバー構築を不要にし、`main` メソッドを実行するだけでWebアプリが動くようにした仕組みです。2026年11月時点の最新系統は4.x（Spring Framework 7 / Spring Security 7ベース）で、3.5系は2026年6月にOSSサポートを終了しています。

### Spring Bootの4つの柱

| 機能 | 内容 |
| --- | --- |
| スターター | `spring-boot-starter-web` など、1行追加するだけで関連ライブラリ一式が入る |
| 自動設定（Auto Configuration） | クラスパス上のライブラリを見て、DB接続やJSON変換などを自動で設定 |
| 組み込みサーバー | Tomcatがjarに入っているため `java -jar` だけで起動 |
| 外部設定 | `application.yml` や環境変数で、環境ごとの値を切り替え（`application-prod.yml` など） |

### 標準的なプロジェクト構成

```
demo/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/example/demo/
    │   │   ├── DemoApplication.java      ← 起動クラス
    │   │   ├── controller/               ← 画面・APIの入口
    │   │   ├── service/                  ← 業務ロジック
    │   │   ├── repository/               ← DBアクセス
    │   │   ├── entity/                   ← テーブルと対応するクラス
    │   │   ├── dto/                      ← 画面やAPIとの受け渡し用
    │   │   └── config/                   ← Securityなどの設定
    │   └── resources/
    │       ├── application.yml           ← 設定ファイル
    │       ├── templates/                ← ThymeleafのHTML
    │       └── static/                   ← CSS / JS / 画像
    └── test/java/...                     ← JUnitテスト
```

### 起動クラス

```java
@SpringBootApplication // = @Configuration + @EnableAutoConfiguration + @ComponentScan
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

`@ComponentScan` により、このクラスと同じパッケージ以下の `@Component` 類が自動でBean登録されます。起動クラスは必ず一番上のパッケージに置きます。

### 設定ファイル `application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/demo
    username: demo
    password: ${DB_PASSWORD}   # パスワードは環境変数から読む
  jpa:
    hibernate:
      ddl-auto: validate       # 本番では create / update を使わない
    show-sql: true

logging:
  level:
    com.example.demo: DEBUG
```

### 最小のREST API

```java
@RestController               // 戻り値をJSONで返す
@RequestMapping("/api/hello")
public class HelloController {

    @GetMapping               // GET /api/hello?name=山田
    public Map<String, String> hello(@RequestParam(defaultValue = "World") String name) {
        return Map.of("message", "Hello, " + name);
    }
}
// → {"message":"Hello, 山田"}
```

| アノテーション | HTTP | 用途 |
| --- | --- | --- |
| `@GetMapping` | GET | 取得 |
| `@PostMapping` | POST | 新規登録 |
| `@PutMapping` | PUT | 更新 |
| `@DeleteMapping` | DELETE | 削除 |
| `@PathVariable` | — | URLの一部を受け取る（`/users/{id}`） |
| `@RequestParam` | — | クエリパラメータを受け取る（`?name=`） |
| `@RequestBody` | — | リクエストのJSONをオブジェクトに変換 |
| `@Valid` | — | 入力チェック（`@NotBlank` など）を実行 |

### 例外の一括ハンドリング

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(NoSuchElementException e) {
        return Map.of("error", "データが見つかりません");
    }
}
```

参考：[Spring Boot 4.1.0 リリース告知](https://spring.io/blog/2026/06/10/spring-boot-4/)

## 7. MVCモデル

MVCは、画面を持つアプリを **Model（データと業務処理）・View（画面）・Controller（入力の受付と指示）** の3つに分ける設計パターンです。画面を変えても業務ロジックに影響しない、という状態を作るのが目的です。

```mermaid
flowchart LR
    B["ブラウザ<br/>① GET /patients"] --> D["DispatcherServlet<br/>② URLで振り分ける"]
    D --> C["Controller（C）<br/>③ 入力を受け処理依頼"]
    C --> S["Service<br/>④ 業務ルールを実行"]
    S --> R["Repository<br/>⑤ SQLでDBを読み書き"]
    R --> DB[("DB")]
    C --> M["Model（M）<br/>⑥ 画面用データ"]
    M --> V["View（V）<br/>⑦ ThymeleafでHTML生成"]
    V -- "⑧ HTMLを返す" --> B
    classDef mvc fill:#e7f1fb,stroke:#2f6fde,stroke-width:2px;
    class C,M,V mvc;
```

Spring MVCでは、すべてのリクエストを `DispatcherServlet`（フロントコントローラー）が受け、担当のControllerに振り分けます。ControllerはServiceに処理を任せ、結果をModelに詰めてView名を返します。

### 各層の責任（書いてよいこと・いけないこと）

| 層 | 書くこと | 書いてはいけないこと |
| --- | --- | --- |
| Controller | リクエストの受け取り、入力チェック結果の判定、画面遷移 | 業務ルール、SQL |
| Service | 業務ルール、トランザクション境界、複数Repositoryの組み合わせ | HTTPや画面の都合（`HttpServletRequest` など） |
| Repository | DBへの問い合わせ | 業務判断 |
| View | 受け取ったデータの表示 | 計算やDBアクセス |

### サンプル：患者の一覧と登録

**① 入力フォーム（入力チェック付き）**

```java
public record PatientForm(
        @NotBlank(message = "氏名は必須です") @Size(max = 100) String name,
        @Min(0) @Max(150) Integer age) {}
```

**② Controller**

```java
@Controller
@RequestMapping("/patients")
public class PatientController {
    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping                                   // 一覧表示
    public String list(Model model) {
        model.addAttribute("patients", patientService.findAll()); // Modelに詰める
        return "patients/list";                   // templates/patients/list.html を表示
    }

    @GetMapping("/new")                           // 登録画面
    public String form(Model model) {
        model.addAttribute("form", new PatientForm("", null));
        return "patients/form";
    }

    @PostMapping                                  // 登録処理
    public String create(@Valid @ModelAttribute("form") PatientForm form,
                         BindingResult result) {
        if (result.hasErrors()) {
            return "patients/form";               // エラーなら入力画面に戻す
        }
        patientService.register(form);
        return "redirect:/patients";              // PRGパターン：二重送信を防ぐ
    }
}
```

**③ Service**

```java
@Service
public class PatientService {
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional(readOnly = true)
    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    @Transactional
    public void register(PatientForm form) {
        patientRepository.save(new Patient(form.name(), form.age()));
    }
}
```

**④ View（`templates/patients/list.html`）**

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<body>
  <h1>患者一覧</h1>
  <a th:href="@{/patients/new}">新規登録</a>
  <table>
    <tr><th>ID</th><th>氏名</th><th>年齢</th></tr>
    <tr th:each="p : ${patients}">
      <td th:text="${p.id}"></td>
      <td th:text="${p.name}"></td>   <!-- th:text は自動でHTMLエスケープ（XSS対策） -->
      <td th:text="${p.age}"></td>
    </tr>
  </table>
</body>
</html>
```

### MVCとREST APIの違い

|  | 画面型（MVC） | REST API型 |
| --- | --- | --- |
| アノテーション | `@Controller` | `@RestController` |
| 戻り値 | View名（文字列） | オブジェクト（JSONに自動変換） |
| View | ThymeleafがサーバーでHTMLを作る | Reactやスマホアプリが画面を作る |

どちらもController・Service・Repositoryの3層構造は同じです。変わるのは「最後にHTMLを返すかJSONを返すか」だけです。

## 8. Spring Security

Spring Securityは、リクエストがControllerに届く前に「フィルターチェーン」で検問し、認証と認可を行うフレームワークです。依存関係に追加するだけで、全URLにログインが必要な状態になります。

### 認証と認可の違い

|  | 認証（Authentication） | 認可（Authorization） |
| --- | --- | --- |
| 問い | あなたは誰？ | あなたは何をしてよい？ |
| 例 | IDとパスワードでログイン | 管理者だけがユーザー削除できる |
| 失敗時 | 401 Unauthorized | 403 Forbidden |

### 処理の流れ

1. リクエストが来ると `SecurityFilterChain`（フィルターの列）を順に通る
2. ログイン時は `AuthenticationManager` が `UserDetailsService` でユーザーを検索し、`PasswordEncoder` でパスワードを照合する
3. 成功すると認証情報が `SecurityContext` に保存される（画面系はセッション、APIはトークンが多い）
4. URLごとのルール（ロール）を確認し、許可されればControllerへ、だめなら401/403を返す

### 設定クラス（画面ログイン型）

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // @PreAuthorize を使えるようにする
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**").permitAll() // 誰でもOK
                .requestMatchers("/admin/**").hasRole("ADMIN")    // 管理者のみ
                .anyRequest().authenticated()                     // それ以外はログイン必須
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/patients", true)
            )
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // パスワードは必ずハッシュ化して保存
    }
}
```

### DBのユーザーでログインする

```java
@Service
public class LoginUserService implements UserDetailsService {
    private final UserRepository userRepository;

    public LoginUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
        return User.withUsername(u.getUsername())
                .password(u.getPasswordHash())   // BCryptでハッシュ化済みの値
                .roles(u.getRole())              // "ADMIN" など
                .build();
    }
}
```

### メソッド単位の認可とログインユーザーの取得

```java
@Service
public class UserAdminService {
    @PreAuthorize("hasRole('ADMIN')") // ADMIN以外が呼ぶと AccessDeniedException
    public void deleteUser(Long id) { ... }
}

@GetMapping("/me")
public String me(@AuthenticationPrincipal UserDetails user) {
    return user.getUsername();
}
```

### 主な機能と注意点

| 機能 | 内容 | 注意点 |
| --- | --- | --- |
| CSRF対策 | フォームにトークンを埋め込み、なりすまし送信を防ぐ | デフォルト有効。Thymeleafなら自動で埋め込まれる |
| パスワードハッシュ | BCryptなどで不可逆変換 | 平文保存は厳禁 |
| セッション管理 | ログイン後にセッションIDを変更（セッション固定化対策） | デフォルト有効 |
| JWT / OAuth2 | APIや外部IdP（Google、Entra ID）連携 | `spring-boot-starter-oauth2-resource-server` / `oauth2-client` を使う |
| テスト | `@WithMockUser(roles = "ADMIN")` でログイン状態を再現 | `spring-security-test` が必要 |

医療情報のような機微データを扱うシステムでは、画面でボタンを隠すだけでなく、サーバー側（URLとメソッド）で必ず認可チェックを行います。

## 9. DBアクセスとDBA

JavaからDBを操作する方法は「JDBC（生SQL）→ MyBatis（SQLをXML/アノテーションで管理）→ JPA（SQLをほぼ書かない）」の3段階で、日本の業務系ではMyBatisとJPAが二大勢力です。どれも底ではJDBCとSQLが動いているので、まずSQLを押さえます。

### DBAとは

DBA（Database Administrator）は、データベースを設計・構築・運用する専門職です。アプリ開発者は「SQLを書く側」、DBAは「DBを守り速く動かす側」という分担です。

| DBAの仕事 | 具体的な内容 | 開発者との接点 |
| --- | --- | --- |
| 設計 | テーブル設計・正規化・インデックス設計 | ER図・テーブル定義書のレビュー |
| 性能チューニング | 実行計画（EXPLAIN）の分析、遅いSQLの改善 | 「このSQLが遅い」と指摘が来る |
| バックアップ・リカバリ | 定期バックアップ、障害時の復旧 | リリース前のバックアップ取得依頼 |
| セキュリティ | ユーザーと権限（GRANT）管理、監査ログ | アプリ用ユーザーの権限申請 |
| 容量・監視 | ディスク、接続数、ロック待ちの監視 | コネクションプール設定の相談 |
| リリース管理 | DDLの適用、マイグレーションの承認 | FlywayのSQLレビュー |

### SQLの基礎

```sql
-- テーブル作成（DDL）
CREATE TABLE patient (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    birth_date  DATE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_patient_name ON patient(name);

-- CRUD（DML）
INSERT INTO patient (name, birth_date) VALUES ('山田太郎', '1980-04-01');
SELECT id, name FROM patient WHERE name LIKE '山田%' ORDER BY id;
UPDATE patient SET name = '山田花子' WHERE id = 1;
DELETE FROM patient WHERE id = 1;

-- 結合（JOIN）
SELECT p.name, r.visit_date
FROM patient p
JOIN reservation r ON r.patient_id = p.id
WHERE r.visit_date >= '2026-12-01';
```

### 方法① JDBC（一番下の層）

Java標準のDB接続APIです。他の方法も内部ではこれを使っています。

```java
String sql = "SELECT id, name FROM patient WHERE id = ?";
try (Connection con = dataSource.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)) {
    ps.setLong(1, 1L);                 // ? に値を埋める（SQLインジェクション対策）
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            System.out.println(rs.getLong("id") + " " + rs.getString("name"));
        }
    }
}
```

Springでは定型処理を省いた `JdbcClient` が使えます。

```java
List<PatientDto> list = jdbcClient
        .sql("SELECT id, name, age FROM patient WHERE name LIKE :name")
        .param("name", "山田%")
        .query(PatientDto.class)
        .list();
```

絶対にやってはいけないのは `"... WHERE name = '" + input + "'"` のような文字列連結です。SQLインジェクションの原因になります。

### 方法② Spring Data JPA（SQLを書かない）

JPAは「クラス＝テーブル」として扱うORM（Object-Relational Mapping）で、実装はHibernateです。

```java
@Entity
@Table(name = "patient")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    private LocalDate birthDate;   // birth_date 列に自動対応

    @OneToMany(mappedBy = "patient")
    private List<Reservation> reservations;

    protected Patient() {}         // JPA用の引数なしコンストラクタ（必須）
    // getter / setter 省略
}

// インターフェースを書くだけで実装はSpringが自動生成
public interface PatientRepository extends JpaRepository<Patient, Long> {
    // メソッド名からSQLを生成：WHERE name LIKE ? ORDER BY id
    List<Patient> findByNameStartingWithOrderById(String prefix);

    // 複雑なものはJPQLで書く
    @Query("SELECT p FROM Patient p WHERE p.birthDate < :date")
    List<Patient> findOlderThan(@Param("date") LocalDate date);
}

// 使う側
patientRepository.save(patient);       // INSERT / UPDATE
patientRepository.findById(1L);        // SELECT（Optionalで返る）
patientRepository.deleteById(1L);      // DELETE
```

注意：関連テーブルをループで読むと、親1件＋子N件のSQLが飛ぶ「N+1問題」が起きます。`JOIN FETCH` や `@EntityGraph` でまとめて取得します。

### 方法③ MyBatis（SQLを自分で管理する）

SQLをXMLに書き、Javaのメソッドと紐づけます。DBAがSQLをレビューしやすく、複雑な集計SQLが多い案件で好まれます。

```java
@Mapper
public interface PatientMapper {
    PatientDto findById(Long id);
    List<PatientDto> search(@Param("name") String name);
}
```

```xml
<!-- resources/mapper/PatientMapper.xml -->
<mapper namespace="com.example.demo.repository.PatientMapper">
    <select id="findById" resultType="com.example.demo.dto.PatientDto">
        SELECT id, name, age FROM patient WHERE id = #{id}
    </select>

    <!-- 動的SQL：条件があるときだけWHERE句を付ける -->
    <select id="search" resultType="com.example.demo.dto.PatientDto">
        SELECT id, name, age FROM patient
        <where>
            <if test="name != null">name LIKE CONCAT(#{name}, '%')</if>
        </where>
    </select>
</mapper>
```

`#{}` はバインド変数（安全）、`${}` は文字列の埋め込み（危険）です。基本は `#{}` を使います。

### 3つの比較

|  | JDBC / JdbcClient | MyBatis | Spring Data JPA |
| --- | --- | --- | --- |
| SQL | 自分で書く | 自分で書く（XML） | ほぼ自動生成 |
| 学習コスト | 低 | 中 | 高（永続化コンテキストの理解が必要） |
| 得意な場面 | 小規模・単発処理 | 複雑な検索・集計、既存DB | 単純なCRUDが多い新規開発 |
| 性能の読みやすさ | 高 | 高 | 低（発行SQLの確認が必要） |

### トランザクション

トランザクションは「全部成功するか、全部なかったことにするか」を保証する仕組みです。SpringではServiceのメソッドに `@Transactional` を付けます。

```java
@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final SlotRepository slotRepository;

    public ReservationService(ReservationRepository r, SlotRepository s) {
        this.reservationRepository = r;
        this.slotRepository = s;
    }

    @Transactional // 途中で例外が出たら両方ともロールバック
    public void reserve(Long patientId, Long slotId) {
        Slot slot = slotRepository.findById(slotId).orElseThrow();
        slot.decreaseCapacity();                    // ① 空き枠を減らす
        reservationRepository.save(new Reservation(patientId, slotId)); // ② 予約を登録
    }

    @Transactional(readOnly = true) // 参照だけならreadOnlyで最適化
    public List<Reservation> list(Long patientId) { ... }
}
```

| つまずきポイント | 内容 |
| --- | --- |
| チェック例外 | デフォルトでは `RuntimeException` だけロールバック。必要なら `rollbackFor = Exception.class` |
| 同じクラス内の呼び出し | AOPを通らないため `@Transactional` が効かない |
| `private` メソッド | 同様に効かない。`public` に付ける |
| 付ける層 | ControllerやRepositoryではなくServiceに付ける |

## 10. Javaのデザインパターン

デザインパターンは「よくある設計の悩みに対する定番の解き方」に名前を付けたもので、GoF（Gang of Four）の23パターンが有名です。Spring自体が多くのパターンでできているため、まず下の6つを押さえれば十分です。

| パターン | 分類 | 解決する悩み | Spring / Java標準での例 |
| --- | --- | --- | --- |
| Singleton | 生成 | インスタンスをアプリ全1つにしたい | SpringのBean（デフォルトスコープ） |
| Factory Method | 生成 | 条件によって作るクラスを切り替えたい | `List.of()`、`@Bean` メソッド |
| Builder | 生成 | 引数が多いオブジェクトを読みやすく作りたい | `User.withUsername()...build()`、Lombok `@Builder` |
| Strategy | 振る舞い | アルゴリズムを差し替えたい | `PasswordEncoder`、`Comparator` |
| Observer | 振る舞い | 何かが起きたら複数の相手に知らせたい | `ApplicationEventPublisher` と `@EventListener` |
| Template Method | 振る舞い | 処理の流れは共通で一部だけ変えたい | `JdbcTemplate`、第3章の `Payment` |

### Singleton：1つだけ作る

```java
public final class AppConfig {
    private static final AppConfig INSTANCE = new AppConfig();
    private AppConfig() {}                       // 外から new させない
    public static AppConfig getInstance() { return INSTANCE; }
}
```

Springを使うなら自作する必要はありません。`@Service` などのBeanは最初からSingletonです。そのため **Beanにリクエストごとの状態（ユーザー名など）をフィールドで持たせてはいけません**。複数ユーザーで値が混ざります。

### Factory Method：生成を任せる

```java
public class NotifierFactory {
    public static Notifier create(String type) {
        return switch (type) {
            case "mail"  -> new MailNotifier();
            case "slack" -> new SlackNotifier();
            default -> throw new IllegalArgumentException("未対応: " + type);
        };
    }
}
Notifier n = NotifierFactory.create("mail"); // 呼ぶ側は具体クラスを知らない
```

### Builder：引数が多いとき

```java
public class SearchCondition {
    private final String name;
    private final LocalDate from;
    private final int limit;

    private SearchCondition(Builder b) {
        this.name = b.name; this.from = b.from; this.limit = b.limit;
    }

    public static class Builder {
        private String name;
        private LocalDate from;
        private int limit = 20;               // デフォルト値
        public Builder name(String v)    { this.name = v; return this; }
        public Builder from(LocalDate v) { this.from = v; return this; }
        public Builder limit(int v)      { this.limit = v; return this; }
        public SearchCondition build()   { return new SearchCondition(this); }
    }
}

var cond = new SearchCondition.Builder()
        .name("山田")
        .limit(50)
        .build();  // どの引数が何か一目でわかる
```

### Strategy：アルゴリズムを差し替える

```java
public interface FeeStrategy { int calc(int base); }

@Component("normal")  class NormalFee implements FeeStrategy { public int calc(int b) { return b; } }
@Component("elderly") class ElderlyFee implements FeeStrategy { public int calc(int b) { return b / 10; } }

@Service
public class FeeService {
    private final Map<String, FeeStrategy> strategies; // SpringがBean名→実装のMapを注入
    public FeeService(Map<String, FeeStrategy> strategies) { this.strategies = strategies; }

    public int fee(String type, int base) {
        return strategies.get(type).calc(base); // if文の分岐が不要になる
    }
}
```

### Observer：イベントを通知する

```java
public record ReservationCreated(Long reservationId) {}

@Service
public class ReservationService {
    private final ApplicationEventPublisher publisher;
    public ReservationService(ApplicationEventPublisher publisher) { this.publisher = publisher; }

    public void reserve() {
        // ...予約登録...
        publisher.publishEvent(new ReservationCreated(1L)); // 発行側は受信者を知らない
    }
}

@Component
public class MailListener {
    @EventListener
    public void on(ReservationCreated e) { System.out.println("予約メール送信: " + e.reservationId()); }
}
```

### Template Method：流れを固定して一部だけ変える

第3章「具体と抽象」の `Payment` クラスがそのままTemplate Methodです。`pay()` が処理の流れ（テンプレート）を決め、`doPay()` だけを子クラスが実装します。Springの `JdbcTemplate` も、接続・例外処理・クローズという流れを固定し、SQLと結果の詰め替えだけを利用者に任せています。

### パターンの土台にある設計原則（SOLID）

| 原則 | 意味 |
| --- | --- |
| S：単一責任 | 1つのクラスの変更理由は1つだけ |
| O：開放閉鎖 | 機能追加は「新しいクラスを足す」で対応し、既存コードは直さない |
| L：リスコフの置換 | 子クラスは親クラスの代わりに使えること |
| I：インターフェース分離 | 使わないメソッドの実装を強制しない（小さく分ける） |
| D：依存性逆転 | 具体ではなく抽象に依存する（＝DIの考え方） |

## 11. 学習ロードマップと用語集

### 学習ロードマップ

1. **文法**：第2章のコードを写経し、`javac` と `java` で動かす
2. **オブジェクト指向**：`Patient`・`Payment` を自分で拡張してみる（QRコード決済を足すなど）
3. **開発環境**：Spring Initializrで雛形を作り、`/api/hello` を返す
4. **CRUDアプリ**：第7章のMVCサンプルで患者の一覧・登録・更新・削除を作る
5. **ログイン**：Spring Securityでログイン画面とADMIN権限を追加する
6. **テスト**：JUnit 5とMockitoでServiceの単体テスト、`@SpringBootTest` で結合テストを書く
7. **リファクタリング**：第10章のパターンでif文の分岐を整理する
8. **運用**：DockerでDBとアプリを起動し、Actuatorでヘルスチェックする

資格で知識を固めるなら、Oracle認定Javaプログラマ（Silver → Gold）とSpring認定資格が定番です。

### 用語集

| 用語 | 意味 |
| --- | --- |
| アノテーション | `@` で始まる目印。フレームワークが読んで動作を決める |
| Bean | Springが生成・管理するオブジェクト |
| DI | 使う部品を外から渡してもらう仕組み |
| IoC | 制御の反転。自分のコードをフレームワークが呼ぶ |
| AOP | ログ・トランザクションなど共通処理を差し込む仕組み |
| DTO | 層の間でデータを運ぶためだけのクラス（`record` が便利） |
| Entity | DBのテーブルと対応するクラス |
| ORM | オブジェクトとテーブルを自動で対応付ける技術（JPA / Hibernate） |
| JDBC | Java標準のDB接続API |
| REST API | URLとHTTPメソッドでリソースを操作するAPI設計 |
| JSON | APIでよく使うデータ形式。SpringではJacksonが自動変換 |
| Thymeleaf | Spring Bootで標準的なHTMLテンプレートエンジン |
| Lombok | `@Getter` などでgetter/setterを自動生成するライブラリ |
| Flyway | DBのテーブル変更をバージョン管理するツール |
| CSRF | 他サイトからのなりすましリクエスト攻撃 |
| JUnit / Mockito | テストフレームワーク / モック（偽物）作成ライブラリ |

### 参考リンク

- [Spring Boot 公式ドキュメント](https://docs.spring.io/spring-boot/)
- [Spring Security 公式ドキュメント](https://docs.spring.io/spring-security/reference/)
- [Spring Initializr](https://start.spring.io/)
- [Oracle Java SE Support Roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)
- [Spring Boot 4.1.0 リリース告知](https://spring.io/blog/2026/06/10/spring-boot-4/)
