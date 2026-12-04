package pl.merito.studyplanner.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pl.merito.studyplanner.model.Subject;
import pl.merito.studyplanner.model.Task;
import pl.merito.studyplanner.model.TaskValidator;
import pl.merito.studyplanner.repository.SubjectRepository;
import pl.merito.studyplanner.repository.TaskRepository;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet(urlPatterns = {"/tasks", "/tasks/details", "/tasks/add", "/tasks/edit", "/tasks/delete"})
public class TaskController extends HttpServlet {
    private TaskRepository tasks;
    private SubjectRepository subjects;

    @Override
    public void init() throws ServletException {
        tasks = (TaskRepository) getServletContext().getAttribute("taskRepository");
        subjects = (SubjectRepository) getServletContext().getAttribute("subjectRepository");
        if (tasks == null || subjects == null) {
            throw new ServletException("Brak repozytoriów. Sprawdź AppInitializer.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/tasks" -> list(req, resp);
            case "/tasks/details" -> details(req, resp);
            case "/tasks/add" -> showForm(req, resp, false, null, emptyForm());
            case "/tasks/edit" -> editForm(req, resp);
            case "/tasks/delete" -> {
                resp.setHeader("Allow", "POST");
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        switch (req.getServletPath()) {
            case "/tasks/add", "/tasks/edit" -> save(req, resp);
            case "/tasks/delete" -> delete(req, resp);
            default -> {
                resp.setHeader("Allow", "GET, HEAD");
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("tasks", tasks.search(req.getParameter("q")));
        forward("tasks/list", req, resp);
    }

    private void details(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Optional<Task> task = findTask(req.getParameter("id"));
        if (task.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Nie znaleziono zadania.");
            return;
        }
        req.setAttribute("task", task.get());
        forward("tasks/details", req, resp);
    }

    private void editForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Optional<Task> task = findTask(req.getParameter("id"));
        if (task.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Nie znaleziono zadania.");
            return;
        }
        Task value = task.get();
        Map<String, String> form = emptyForm();
        form.put("title", value.getTitle());
        form.put("subjectId", value.getSubject().getId().toString());
        form.put("estimatedMinutes", Integer.toString(value.getEstimatedMinutes()));
        form.put("completed", Boolean.toString(value.isCompleted()));
        showForm(req, resp, true, value.getId(), form);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          boolean editing, Long id, Map<String, String> form)
            throws ServletException, IOException {
        req.setAttribute("editing", editing);
        req.setAttribute("taskId", id);
        req.setAttribute("form", form);
        req.setAttribute("subjects", subjects.findAll());
        forward("tasks/form", req, resp);
    }

    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        boolean editing = "/tasks/edit".equals(req.getServletPath());
        Optional<Task> old = editing ? findTask(req.getParameter("id")) : Optional.empty();
        if (editing && old.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Nie znaleziono zadania do edycji.");
            return;
        }

        // Po błędzie odtwarzamy dokładnie POST, także puste pola i odznaczony checkbox.
        Map<String, String> form = new LinkedHashMap<>();
        form.put("title", text(req.getParameter("title")));
        form.put("subjectId", text(req.getParameter("subjectId")));
        form.put("estimatedMinutes", text(req.getParameter("estimatedMinutes")));
        form.put("completed", Boolean.toString(req.getParameter("completed") != null));
        Map<String, String> errors = TaskValidator.validate(
                form.get("title"), form.get("subjectId"), form.get("estimatedMinutes"));
        Optional<Subject> subject = parseId(form.get("subjectId")).flatMap(subjects::findById);
        if (!errors.containsKey("subjectId") && subject.isEmpty()) {
            errors.put("subjectId", "Wybrany przedmiot nie istnieje.");
        }
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(req, resp, editing, old.map(Task::getId).orElse(null), form);
            return;
        }

        Task task = new Task(form.get("title").strip(), subject.orElseThrow(),
                Integer.parseInt(form.get("estimatedMinutes").strip()));
        task.setCompleted(Boolean.parseBoolean(form.get("completed")));
        if (editing) {
            task.setId(old.orElseThrow().getId());
            if (!tasks.update(task)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Zadanie zostało usunięte.");
                return;
            }
        } else {
            tasks.save(task);
            HttpSession session = req.getSession();
            synchronized (session) {
                Integer count = (Integer) session.getAttribute("addedCount");
                session.setAttribute("addedCount", count == null ? 1 : count + 1);
                session.setAttribute("lastTitle", task.getTitle());
            }
        }
        resp.sendRedirect(req.getContextPath() + "/tasks");
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Optional<Long> id = parseId(req.getParameter("id"));
        if (id.isEmpty() || !tasks.deleteById(id.get())) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Nie znaleziono zadania do usunięcia.");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/tasks");
    }

    private Optional<Task> findTask(String text) {
        return parseId(text).flatMap(tasks::findById);
    }

    private Optional<Long> parseId(String text) {
        try {
            long id = Long.parseLong(text == null ? "" : text.strip());
            return id > 0 ? Optional.of(id) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    private static Map<String, String> emptyForm() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("title", "");
        values.put("subjectId", "");
        values.put("estimatedMinutes", "");
        values.put("completed", "false");
        return values;
    }

    private void forward(String view, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }
}
