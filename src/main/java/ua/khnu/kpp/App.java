package ua.khnu.kpp;

import java.time.LocalDate;

public final class App {
    public static void main(String[] args) {
        User owner = new User(1, "Автор курсу");
        User editor = new User(2, "Редактор");
        Project project = new Project(1, "Курс вiдеоурокiв", owner);

        Task task = new Task(
                1,
                "Записати курс",
                project,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10),
                new VariantPolicy()
        );

        task.assign(editor);
        task.start();

        try {
            task.complete(LocalDate.of(2026, 12, 5), 2, 0, true);
        } catch (IllegalStateException e) {
            System.out.println("Завершення вiдхилено: " + e.getMessage());
        }
        System.out.println("Стан пiсля вiдмови: " + task.status());

        task.complete(LocalDate.of(2026, 12, 5), 3, 2, true);
        System.out.println("Фiнальний стан: " + task.status());
    }
}