package pl.merito.studyplanner.model;

public class Subject {
    private Long id;
    private String name;

    public Subject() { }
    public Subject(String name) { this.name = name; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
