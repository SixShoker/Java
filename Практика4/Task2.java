package JavaW.Practice4;

public class Task2 {
    public static void main(String[] args) {
        System.out.println("=== Задание 2: Checked vs Unchecked ===");
        System.out.println("Ситуация | Что происходит | Checked/Unchecked/Иной | Решение (обоснование)");
        System.out.println("---------|----------------|------------------------|----------------------");

        printRow("1. Неверный аргумент метода",
                "передан null или недопустимое значение",
                "Unchecked (IllegalArgumentException)",
                "fail-fast: программная ошибка, не требует восстановления");

        printRow("2. Отсутствующий файл",
                "FileReader читает несуществующий файл",
                "Checked (IOException/FileNotFoundException)",
                "внешний ресурс, клиент может восстановиться (проверить путь, создать файл)");

        printRow("3. Нарушение состояния",
                "метод вызван в недопустимом состоянии объекта",
                "Unchecked (IllegalStateException)",
                "ошибка использования API, восстанавливать некорректно");

        printRow("4. Сетевой отказ",
                "потеря соединения при запросе",
                "Checked (IOException)",
                "внешнее временное событие, допустимо повторить или уведомить");

        printRow("5. Ошибка конфигурации",
                "отсутствует обязательный параметр в конфиге",
                "Checked (IOException/ConfigurationException по смыслу)",
                "внешние данные, можно обработать и сообщить пользователю");

        printRow("6. Недостаток памяти",
                "OutOfMemoryError при загрузке больших данных",
                "Unchecked (Error)",
                "серьёзная системная ошибка, восстановление обычно невозможно");

        printRow("7. Некорректный формат данных",
                "строка не парсится в число",
                "Unchecked (NumberFormatException)",
                "ошибка входных данных программиста/валидации, fail-fast");

        printRow("8. Доступ запрещён (файл/ресурс)",
                "SecurityException/AccessControlException",
                "Unchecked (RuntimeException/Error-подобные)",
                "зависит от контекста, чаще unchecked — ошибка среды");

        printRow("9. Таймаут операции",
                "время ожидания истекло",
                "Checked (TimeoutException, InterruptedException)",
                "внешнее условие, можно повторить попытку");

        printRow("10. Нарушение инварианта (бизнес)",
                 "бизнес-правило нарушено",
                 "Unchecked (IllegalArgument/State) или Checked (собств.)",
                 "если нарушение — ожидаемый случай бизнеса — можно использовать checked/domain exception");
    }

    private static void printRow(String sit, String desc, String type, String reason) {
        System.out.printf("%-40s | %-30s | %-24s | %s%n", sit, desc, type, reason);
    }
}
