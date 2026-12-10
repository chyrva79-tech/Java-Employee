/**
 * Перелік допустимих посад працівника
 * Кожна посада має назву українською для виведення
 */
public enum Position {
    DEVELOPER("Розробник"),
    TESTER("Тестувальник"),
    DESIGNER("Дизайнер"),
    MANAGER("Менеджер"),
    ACCOUNTANT("Бухгалтер"),
    DIRECTOR("Директор");

    private final String title;

    /**
     * Створює значення переліку з назвою посади
     *
     * @param title назва посади українською
     */
    Position(String title) {
        this.title = title;
    }

    /**
     * Повертає назву посади українською
     *
     * @return назва посади
     */
    public String getTitle() {
        return title;
    }
}
