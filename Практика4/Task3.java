package JavaW.Practice4;

public class Task3 {
    public static void main(String[] args) {
        System.out.println("=== Задание 3: Собственное исключение EnrollmentRejectedException ===");
        try {
            enrollStudent("S001", "C101", "ALREADY_ENROLLED");
        } catch (EnrollmentRejectedException e) {
            System.out.println("Поймано исключение:");
            System.out.println(e.toString());
            System.out.println("studentId=" + e.getStudentId() + ", courseId=" + e.getCourseId() + ", reasonCode=" + e.getReasonCode());
        }

        try {
            enrollStudent("S002", "C102", "CAPACITY_FULL");
        } catch (EnrollmentRejectedException e) {
            System.out.println("\n" + e);
        }

        try {
            enrollStudent("S003", "C103", "PREREQUISITES_MISSING");
        } catch (EnrollmentRejectedException e) {
            System.out.println(e);
        }
    }

    private static void enrollStudent(String studentId, String courseId, String reasonCode) throws EnrollmentRejectedException {
        throw new EnrollmentRejectedException(studentId, courseId, reasonCode);
    }
}

/**
 * Собственное checked-исключение для бизнес-сценария отклонения зачисления.
 * Содержит studentId, courseId, reasonCode.
 */
class EnrollmentRejectedException extends Exception {
    private final String studentId;
    private final String courseId;
    private final String reasonCode;

    public EnrollmentRejectedException(String studentId, String courseId, String reasonCode) {
        super("Зачисление отклонено: studentId=" + studentId + ", courseId=" + courseId + ", reasonCode=" + reasonCode);
        this.studentId = studentId;
        this.courseId = courseId;
        this.reasonCode = reasonCode;
    }

    public EnrollmentRejectedException(String studentId, String courseId, String reasonCode, Throwable cause) {
        super("Зачисление отклонено: studentId=" + studentId + ", courseId=" + courseId + ", reasonCode=" + reasonCode, cause);
        this.studentId = studentId;
        this.courseId = courseId;
        this.reasonCode = reasonCode;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    @Override
    public String toString() {
        return "EnrollmentRejectedException{studentId='" + studentId + "', courseId='" + courseId + "', reasonCode='" + reasonCode + "'}";
    }
}
