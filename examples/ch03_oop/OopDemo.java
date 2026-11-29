import java.time.LocalDate;
import java.util.List;

/**
 * ガイド 第3章「オブジェクト指向」のサンプル。
 * 実行方法：java examples/ch03_oop/OopDemo.java
 *
 * 1ファイルで動かすため、クラスをこのファイルにまとめている。
 * 実際のプロジェクトでは「1クラス = 1ファイル」にする。
 */
public class OopDemo {

    public static void main(String[] args) {
        System.out.println("== クラスとカプセル化 ==");
        Patient p = new Patient("P001", "山田太郎", 45);
        System.out.println(p.getName() + "（" + p.getAge() + "歳）");
        try {
            p.setAge(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("setAge(-1) → " + e.getMessage());
        }

        System.out.println("\n== record ==");
        var dto = new PatientDto("P002", "佐藤花子", 32);
        System.out.println(dto + " / name()=" + dto.name());

        System.out.println("\n== コンストラクタ ==");
        var r1 = new Reservation("P001", LocalDate.of(2026, 12, 1), "外科");
        var r2 = new Reservation("P002", LocalDate.of(2026, 12, 2)); // オーバーロード：内科
        System.out.println(r1);
        System.out.println(r2);
        try {
            new Reservation("", LocalDate.now());
        } catch (IllegalArgumentException e) {
            System.out.println("不正な予約 → " + e.getMessage());
        }

        System.out.println("\n== 継承 ==");
        Employee e = new Employee("一般社員");
        Employee m = new Manager("課長");
        System.out.println(e.name + ": " + e.salary());
        System.out.println(m.name + ": " + m.salary());

        System.out.println("\n== インターフェースとポリモーフィズム ==");
        List<Notifier> notifiers = List.of(new MailNotifier(), new SlackNotifier());
        for (Notifier n : notifiers) {
            n.send("検査結果が登録されました");
        }

        System.out.println("\n== 具体と抽象（抽象クラス） ==");
        List<Payment> payments = List.of(new CreditCardPayment(3000), new CashPayment(1200));
        for (Payment pay : payments) {
            pay.pay(); // 変数の型は抽象、中身は具体
        }
    }
}

// ---------- クラスとカプセル化 ----------
class Patient {
    private final String id;
    private String name;
    private int age;

    public Patient(String id, String name, int age) {
        this.id = id;
        this.name = name;
        setAge(age);
    }

    public void setAge(int age) {
        if (age < 0) throw new IllegalArgumentException("年齢は0以上");
        this.age = age;
    }

    public int getAge() { return age; }
    public String getName() { return name; }
    public String getId() { return id; }
}

record PatientDto(String id, String name, int age) {}

// ---------- コンストラクタ ----------
class Reservation {
    private final String patientId;
    private final LocalDate date;
    private final String department;

    // ① 全部指定するコンストラクタ
    public Reservation(String patientId, LocalDate date, String department) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("患者IDは必須です");
        }
        this.patientId = patientId;
        this.date = date;
        this.department = department;
    }

    // ② オーバーロード：診療科を省略したら「内科」
    public Reservation(String patientId, LocalDate date) {
        this(patientId, date, "内科");
    }

    @Override
    public String toString() {
        return "予約[" + patientId + ", " + date + ", " + department + "]";
    }
}

// ---------- 継承 ----------
class Employee {
    protected String name;
    public Employee(String name) { this.name = name; }
    public int salary() { return 300_000; }
}

class Manager extends Employee {
    public Manager(String name) { super(name); }

    @Override
    public int salary() { return super.salary() + 100_000; }
}

// ---------- インターフェース ----------
interface Notifier {
    void send(String message);
}

class MailNotifier implements Notifier {
    @Override
    public void send(String message) { System.out.println("メール: " + message); }
}

class SlackNotifier implements Notifier {
    @Override
    public void send(String message) { System.out.println("Slack: " + message); }
}

// ---------- 抽象クラス ----------
abstract class Payment {
    protected final int amount;

    protected Payment(int amount) { this.amount = amount; }

    public void pay() {
        System.out.println(amount + "円の支払いを開始");
        doPay();
        System.out.println("支払い完了");
    }

    protected abstract void doPay();
}

class CreditCardPayment extends Payment {
    public CreditCardPayment(int amount) { super(amount); }
    @Override protected void doPay() { System.out.println("  カード会社に問い合わせ"); }
}

class CashPayment extends Payment {
    public CashPayment(int amount) { super(amount); }
    @Override protected void doPay() { System.out.println("  お釣りを計算"); }
}
