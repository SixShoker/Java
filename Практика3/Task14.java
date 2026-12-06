package JavaW.Practice3;

public class Task14 {
    public static void main(String[] args) {
        System.out.println("Задача 14: Наследование взрывает комбинации");
        Format online = new OnlineFormat();
        Format cls = new ClassroomFormat();
        Payment free = new FreePayment();
        Payment fixed = new FixedPayment();
        Payment fixed100 = new FixedPayment(100);
        CourseOffering o1 = new CourseOffering(online, free);
        CourseOffering o2 = new CourseOffering(cls, fixed100);
        System.out.println(o1.describe());
        System.out.println(o2.describe());
        System.out.println("Добавление формата/оплаты - новые компоненты, без 9 подклассов.");
        System.out.println("Основа - композиция независимых осей.");
    }

    interface Format { String name(); }
    static class OnlineFormat implements Format { public String name() { return "ONLINE"; } }
    static class ClassroomFormat implements Format { public String name() { return "CLASSROOM"; } }
    static class HybridFormat implements Format { public String name() { return "HYBRID"; } }

    interface Payment { String desc(); }
    static class FreePayment implements Payment { public String desc() { return "FREE"; } }
    static class FixedPayment implements Payment {
        private final int amount;
        FixedPayment() { this(0); }
        FixedPayment(int amount) { this.amount = amount; }
        public String desc() { return "FIXED(" + amount + ")"; }
    }
    static class SubscriptionPayment implements Payment { public String desc() { return "SUBS"; } }

    static class CourseOffering {
        private final Format f;
        private final Payment p;
        CourseOffering(Format f, Payment p) { this.f = f; this.p = p; }
        String describe() { return f.name() + "/" + p.desc(); }
    }
}
