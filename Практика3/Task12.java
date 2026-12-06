package JavaW.Practice3;

public class Task12 {
    public static void main(String[] args) {
        System.out.println("Задача 12: Sealed-иерархия результата");
        EnrollmentService s = new EnrollmentService();
        EnrollmentResult r1 = s.enroll(true, false, 0);
        EnrollmentResult r2 = s.enroll(false, false, 0);
        EnrollmentResult r3 = s.enroll(true, true, 0);
        print(r1);
        print(r2);
        print(r3);
        System.out.println("--- добавлен WaitListed (permitted) ---");
        System.out.println("Компилятор требует обработать все permitted-типы в exhaustive switch.");
    }

    static void print(EnrollmentResult r) {
        switch (r) {
            case Accepted a -> System.out.println("ACCEPTED: " + a.msg());
            case Rejected j -> System.out.println("REJECTED: " + j.reason());
            case WaitListed w -> System.out.println("WAIT_LISTED: " + w.pos());
        }
    }

    sealed interface EnrollmentResult permits Accepted, Rejected, WaitListed {
    }

    static final class Accepted implements EnrollmentResult {
        private final String msg;
        Accepted(String msg) { this.msg = msg; }
        String msg() { return msg; }
    }

    static final class Rejected implements EnrollmentResult {
        private final String reason;
        Rejected(String reason) { this.reason = reason; }
        String reason() { return reason; }
    }

    static final class WaitListed implements EnrollmentResult {
        private final int pos;
        WaitListed(int pos) { this.pos = pos; }
        int pos() { return pos; }
    }

    static class EnrollmentService {
        EnrollmentResult enroll(boolean ok, boolean full, int pos) {
            if (ok && !full) return new Accepted("OK");
            if (!ok) return new Rejected("DENIED");
            return new WaitListed(pos);
        }
    }
}
