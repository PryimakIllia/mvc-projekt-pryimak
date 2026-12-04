package pl.merito.studyplanner.repository;

import pl.merito.studyplanner.model.Task;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class TaskRepository {
    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<Task> findAll() {
        return tasks.values().stream()
                .sorted(Comparator.comparing(Task::getId))
                .toList();
    }

    public Optional<Task> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(tasks.get(id));
    }

    public synchronized Task save(Task value) {
        Objects.requireNonNull(value, "value");
        if (value.getId() == null) {
            value.setId(nextId.getAndIncrement());
        } else {
            nextId.accumulateAndGet(value.getId() + 1, Math::max);
        }
        tasks.put(value.getId(), value);
        return value;
    }


    public List<Task> search(String query) {
        String q = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        return findAll().stream()
                .filter(task -> task.getTitle().toLowerCase(Locale.ROOT).contains(q)
                        || task.getSubject().getName().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    // Edycja tylko istniejącego rekordu: nie tworzy nowego zadania po usunięciu.
    public synchronized boolean update(Task task) {
        Objects.requireNonNull(task, "task");
        return task.getId() != null && tasks.replace(task.getId(), task) != null;
    }

    public synchronized boolean deleteById(Long id) {
        return id != null && tasks.remove(id) != null;
    }
}
