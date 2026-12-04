package pl.merito.studyplanner.model;

public class Task {
    private Long id;
    private String title;
    private Subject subject;
    private int estimatedMinutes;
    private boolean completed;

    public Task() { }
    public Task(String title, Subject subject, int estimatedMinutes) {
        this.title = title;
        this.subject = subject;
        this.estimatedMinutes = estimatedMinutes;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(int estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
