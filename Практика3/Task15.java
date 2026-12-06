package JavaW.Practice3;

import java.util.*;

public class Task15 {
    public static void main(String[] args) {
        System.out.println("Задача 15: Расширяемый движок правил");
        List<Rule> rules = List.of(
                new AgeRule(18),
                new PrereqRule(Set.of("Java")),
                new CapacityRule(2),
                new ActiveCourseRule(true),
                new InstructorRule("Ivan")
        );
        Engine e = new Engine(rules);
        Context ctx = new Context(20, Set.of("Java"), 0, true, "Ivan");
        RuleResult res = e.evaluate(ctx);
        System.out.println(res);
        System.out.println("--- композиция allOf/anyOf ---");
        Rule all = Rules.allOf(new AgeRule(18), new ActiveCourseRule(true));
        Rule any = Rules.anyOf(new PrereqRule(Set.of("Python")), new PrereqRule(Set.of("Java")));
        System.out.println(e.evaluateWith(all, ctx));
        System.out.println(e.evaluateWith(any, ctx));
        System.out.println(diag());
    }

    static String diag() {
        return "DIAG: Engine->Rule; Rule->(Age/Prereq/Capacity/Active/Instructor/AllOf/AnyOf); Result sealed(Accept/Reject/Wait)";
    }

    static class Context {
        final int age;
        final Set<String> prereq;
        final int enrolled;
        final boolean active;
        final String instr;
        Context(int age, Set<String> prereq, int enrolled, boolean active, String instr) {
            this.age = age;
            this.prereq = prereq;
            this.enrolled = enrolled;
            this.active = active;
            this.instr = instr;
        }
    }

    sealed interface RuleResult permits Accept, Reject, Wait {
        boolean ok();
    }

    static final class Accept implements RuleResult {
        @Override
        public boolean ok() { return true; }
        @Override
        public String toString() { return "ACCEPT"; }
    }

    static final class Reject implements RuleResult {
        private final String reason;
        Reject(String reason) { this.reason = reason; }
        @Override
        public boolean ok() { return false; }
        @Override
        public String toString() { return "REJECT:" + reason; }
    }

    static final class Wait implements RuleResult {
        private final String reason;
        Wait(String reason) { this.reason = reason; }
        @Override
        public boolean ok() { return true; }
        @Override
        public String toString() { return "WAIT:" + reason; }
    }

    interface Rule {
        RuleResult apply(Context ctx);
    }

    static class AgeRule implements Rule {
        private final int min;
        AgeRule(int min) { this.min = min; }
        @Override
        public RuleResult apply(Context ctx) {
            return ctx.age >= min ? new Accept() : new Reject("AGE");
        }
    }

    static class PrereqRule implements Rule {
        private final Set<String> need;
        PrereqRule(Set<String> need) { this.need = Set.copyOf(need); }
        @Override
        public RuleResult apply(Context ctx) {
            return ctx.prereq.containsAll(need) ? new Accept() : new Reject("PREREQ");
        }
    }

    static class CapacityRule implements Rule {
        private final int max;
        CapacityRule(int max) { this.max = max; }
        @Override
        public RuleResult apply(Context ctx) {
            if (ctx.enrolled >= max) return new Wait("FULL");
            return new Accept();
        }
    }

    static class ActiveCourseRule implements Rule {
        private final boolean need;
        ActiveCourseRule(boolean need) { this.need = need; }
        @Override
        public RuleResult apply(Context ctx) {
            return ctx.active == need ? new Accept() : new Reject("INACTIVE");
        }
    }

    static class InstructorRule implements Rule {
        private final String name;
        InstructorRule(String name) { this.name = name; }
        @Override
        public RuleResult apply(Context ctx) {
            return ctx.instr.equals(name) ? new Accept() : new Reject("INSTR");
        }
    }

    static class AllOf implements Rule {
        private final List<Rule> list;
        AllOf(Rule... r) { this.list = List.of(r); }
        @Override
        public RuleResult apply(Context ctx) {
            for (Rule r : list) {
                RuleResult rr = r.apply(ctx);
                if (!rr.ok()) return rr;
            }
            return new Accept();
        }
    }

    static class AnyOf implements Rule {
        private final List<Rule> list;
        AnyOf(Rule... r) { this.list = List.of(r); }
        @Override
        public RuleResult apply(Context ctx) {
            for (Rule r : list) {
                RuleResult rr = r.apply(ctx);
                if (rr.ok()) return rr;
            }
            return new Reject("ANY_FAIL");
        }
    }

    static class Rules {
        static Rule allOf(Rule... r) { return new AllOf(r); }
        static Rule anyOf(Rule... r) { return new AnyOf(r); }
    }

    static class Engine {
        private final List<Rule> rules;
        Engine(List<Rule> rules) { this.rules = List.copyOf(rules); }
        RuleResult evaluate(Context ctx) {
            for (Rule r : rules) {
                RuleResult rr = r.apply(ctx);
                if (!rr.ok()) return rr;
            }
            return new Accept();
        }
        RuleResult evaluateWith(Rule r, Context ctx) {
            return r.apply(ctx);
        }
    }
}
