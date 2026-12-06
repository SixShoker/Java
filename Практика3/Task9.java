package JavaW.Practice3;

import java.util.*;

public class Task9 {
    public static void main(String[] args) {
        System.out.println("Задача 9: Политика допуска как стратегия");
        EnrollmentService s1 = new EnrollmentService(new AgePolicy(18));
        EnrollmentService s2 = new EnrollmentService(new CapacityPolicy(1));
        System.out.println(s1.allow(new Student(20, Set.of("Java"))));
        System.out.println(s2.allow(new Student(20, Set.of("Java"))));
        System.out.println("Добавление новой политики не меняет EnrollmentService.");
    }

    static class Student {
        final int age;
        final Set<String> prereq;
        Student(int age, Set<String> prereq) { this.age = age; this.prereq = prereq; }
    }

    interface EnrollmentPolicy {
        boolean allow(Student s);
    }

    static class AgePolicy implements EnrollmentPolicy {
        private final int min;
        AgePolicy(int min) { this.min = min; }
        @Override
        public boolean allow(Student s) { return s.age >= min; }
    }

    static class PrereqPolicy implements EnrollmentPolicy {
        private final Set<String> need;
        PrereqPolicy(Set<String> need) { this.need = need; }
        @Override
        public boolean allow(Student s) { return s.prereq.containsAll(need); }
    }

    static class CapacityPolicy implements EnrollmentPolicy {
        private final int max;
        private int cur;
        CapacityPolicy(int max) { this.max = max; }
        @Override
        public boolean allow(Student s) {
            if (cur >= max) return false;
            cur++;
            return true;
        }
    }

    static class EnrollmentService {
        private final EnrollmentPolicy p;
        EnrollmentService(EnrollmentPolicy p) { this.p = p; }
        boolean allow(Student s) { return p.allow(s); }
    }
}
