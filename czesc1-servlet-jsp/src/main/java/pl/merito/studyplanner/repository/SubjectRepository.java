package pl.merito.studyplanner.repository;

import pl.merito.studyplanner.model.Subject;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class SubjectRepository {
    private final Map<Long, Subject> subjects = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<Subject> findAll() {
        return subjects.values().stream()
                .sorted(Comparator.comparing(Subject::getName))
                .toList();
    }

    public Optional<Subject> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(subjects.get(id));
    }

    public synchronized Subject save(Subject value) {
        Objects.requireNonNull(value, "value");
        if (value.getId() == null) {
            value.setId(nextId.getAndIncrement());
        } else {
            nextId.accumulateAndGet(value.getId() + 1, Math::max);
        }
        subjects.put(value.getId(), value);
        return value;
    }
}
