package JavaW.Practice5;

public class Task6 {
    public static void main(String[] args) {
        Result<Integer> ok = Result.ok(42);
        Result<String> fail = Result.fail("not found");

        System.out.println("ok:   isSuccess=" + ok.isSuccess() + ", value=" + ok.orElseThrow());
        System.out.println("fail: isSuccess=" + fail.isSuccess() + ", error=" + fail.error());

        System.out.println("--- ошибки ---");
        try {
            Result.ok(null);
        } catch (IllegalArgumentException e) {
            System.out.println("ok(null): " + e.getMessage());
        }
        try {
            Result.fail("");
        } catch (IllegalArgumentException e) {
            System.out.println("fail(\"\"): " + e.getMessage());
        }
        try {
            fail.orElseThrow();
        } catch (IllegalStateException e) {
            System.out.println("fail.orElseThrow(): " + e.getMessage());
        }
        try {
            ok.error();
        } catch (IllegalStateException e) {
            System.out.println("ok.error(): " + e.getMessage());
        }
    }

    static final class Result<T> {
        private final T value;
        private final String error;
        private final boolean success;

        private Result(T value, String error, boolean success) {
            this.value = value;
            this.error = error;
            this.success = success;
        }

        public static <T> Result<T> ok(T value) {
            if (value == null) throw new IllegalArgumentException("value == null");
            return new Result<>(value, null, true);
        }

        public static <T> Result<T> fail(String error) {
            if (error == null || error.isBlank()) throw new IllegalArgumentException("error blank");
            return new Result<>(null, error, false);
        }

        public boolean isSuccess() { return success; }

        public T orElseThrow() {
            if (!success) throw new IllegalStateException(error);
            return value;
        }

        public String error() {
            if (success) throw new IllegalStateException("no error");
            return error;
        }
    }
}
