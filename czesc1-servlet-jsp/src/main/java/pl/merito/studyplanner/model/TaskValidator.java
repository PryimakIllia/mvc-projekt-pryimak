package pl.merito.studyplanner.model;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TaskValidator {
    private TaskValidator() { }

    public static Map<String, String> validate(String title, String subjectId, String minutes) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (title == null || title.isBlank()) {
            errors.put("title", "Nazwa zadania jest wymagana.");
        } else if (title.strip().length() > 120) {
            errors.put("title", "Nazwa zadania może mieć maksymalnie 120 znaków.");
        }
        try {
            if (subjectId == null || subjectId.isBlank()) {
                errors.put("subjectId", "Wybierz przedmiot.");
            } else if (Long.parseLong(subjectId.strip()) < 1) {
                errors.put("subjectId", "Wybierz poprawny przedmiot.");
            }
        } catch (NumberFormatException e) {
            errors.put("subjectId", "Wybierz poprawny przedmiot.");
        }
        try {
            int value = Integer.parseInt(minutes == null ? "" : minutes.strip());
            if (value < 1 || value > 1440) {
                errors.put("estimatedMinutes", "Czas wykonania musi mieścić się w zakresie 1–1440 minut.");
            }
        } catch (NumberFormatException e) {
            errors.put("estimatedMinutes", "Czas wykonania musi być liczbą całkowitą.");
        }
        return errors;
    }
}
