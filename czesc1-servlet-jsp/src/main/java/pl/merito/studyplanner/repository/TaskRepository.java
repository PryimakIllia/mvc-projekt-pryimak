package pl.merito.studyplanner.repository;

import pl.merito.studyplanner.model.Task;
import java.util.Comparator;
import java.util.List;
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
}
