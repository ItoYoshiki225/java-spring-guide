import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * ガイド 第10章「Javaのデザインパターン」のサンプル（Springなしの素のJava版）。
 * 実行方法：java examples/ch10_patterns/PatternsDemo.java
 *
 * Spring版のObserver（ApplicationEventPublisher）は app/ の PatientService を参照。
 */
public class PatternsDemo {

    public static void main(String[] args) {
        System.out.println("== Singleton ==");
        System.out.println("同じインスタンス？ " + (AppConfig.getInstance() == AppConfig.getInstance()));

        System.out.println("\n== Factory Method ==");
        NotifierFactory.create("mail").send("予約を受け付けました");
        NotifierFactory.create("slack").send("予約を受け付けました");

        System.out.println("\n== Builder ==");
        var cond = new SearchCondition.Builder()
                .name("山田")
                .limit(50)
                .build();
        System.out.println(cond);

        System.out.println("\n== Strategy ==");
        var feeService = new FeeService(Map.of(
                "normal", new NormalFee(),
                "elderly", new ElderlyFee()));
        System.out.println("一般:   " + feeService.fee("normal", 5000) + "円");
        System.out.println("高齢者: " + feeService.fee("elderly", 5000) + "円");

        System.out.println("\n== Observer ==");
        var publisher = new EventPublisher();
        publisher.subscribe(e -> System.out.println("メール送信: 予約ID " + e));
        publisher.subscribe(e -> System.out.println("監査ログ記録: 予約ID " + e));
        publisher.publish(1L);

        System.out.println("\n== Template Method ==");
        new CsvReport().output();
        new PdfReport().output();
    }
}

// ---------- Singleton ----------
final class AppConfig {
    private static final AppConfig INSTANCE = new AppConfig();
    private AppConfig() {}
    public static AppConfig getInstance() { return INSTANCE; }
}

// ---------- Factory Method ----------
interface Notifier { void send(String message); }
class MailNotifier implements Notifier { public void send(String m) { System.out.println("メール: " + m); } }
class SlackNotifier implements Notifier { public void send(String m) { System.out.println("Slack: " + m); } }

class NotifierFactory {
    public static Notifier create(String type) {
        return switch (type) {
            case "mail" -> new MailNotifier();
            case "slack" -> new SlackNotifier();
            default -> throw new IllegalArgumentException("未対応: " + type);
        };
    }
}

// ---------- Builder ----------
class SearchCondition {
    private final String name;
    private final LocalDate from;
    private final int limit;

    private SearchCondition(Builder b) {
        this.name = b.name;
        this.from = b.from;
        this.limit = b.limit;
    }

    @Override
    public String toString() {
        return "SearchCondition[name=" + name + ", from=" + from + ", limit=" + limit + "]";
    }

    static class Builder {
        private String name;
        private LocalDate from;
        private int limit = 20; // デフォルト値

        Builder name(String v) { this.name = v; return this; }
        Builder from(LocalDate v) { this.from = v; return this; }
        Builder limit(int v) { this.limit = v; return this; }
        SearchCondition build() { return new SearchCondition(this); }
    }
}

// ---------- Strategy ----------
interface FeeStrategy { int calc(int base); }
class NormalFee implements FeeStrategy { public int calc(int b) { return b; } }
class ElderlyFee implements FeeStrategy { public int calc(int b) { return b / 10; } }

class FeeService {
    private final Map<String, FeeStrategy> strategies;
    FeeService(Map<String, FeeStrategy> strategies) { this.strategies = strategies; }

    int fee(String type, int base) {
        return strategies.get(type).calc(base); // if文の分岐が不要
    }
}

// ---------- Observer ----------
class EventPublisher {
    private final List<Consumer<Long>> listeners = new ArrayList<>();
    void subscribe(Consumer<Long> listener) { listeners.add(listener); }
    void publish(Long reservationId) { listeners.forEach(l -> l.accept(reservationId)); }
}

// ---------- Template Method ----------
abstract class Report {
    // 処理の流れ（テンプレート）は固定
    public final void output() {
        System.out.println("[" + format() + "] ヘッダー出力");
        body();
        System.out.println("[" + format() + "] フッター出力");
    }

    protected abstract String format();
    protected abstract void body();
}

class CsvReport extends Report {
    protected String format() { return "CSV"; }
    protected void body() { System.out.println("  id,name\n  1,山田太郎"); }
}

class PdfReport extends Report {
    protected String format() { return "PDF"; }
    protected void body() { System.out.println("  （PDFレイアウトで患者一覧を描画）"); }
}
