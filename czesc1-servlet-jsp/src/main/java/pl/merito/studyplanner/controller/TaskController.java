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
import java.util.Map;
import java.util.Optional;

@WebServlet(urlPatterns = {"/tasks", "/tasks/details", "/tasks/add"})
public class TaskController extends HttpServlet {
    // Wspólne repozytoria, nie dane bieżącego użytkownika.
    private TaskRepository tasks;
    private SubjectRepository subjects;

    @Override
    public void init() throws ServletException {
        tasks = (TaskRepository) getServletContext().getAttribute("taskRepository");
        subjects = (SubjectRepository) getServletContext().getAttribute("subjectRepository");
        if (tasks == null || subjects == null) {
            throw new ServletException("Brak repozytoriów. Sprawdź AppInitializer i @WebListener.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/tasks" -> list(req, resp);
            case "/tasks/details" -> details(req, resp);
            case "/tasks/add" -> showForm(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!"/tasks/add".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        add(req, resp);
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("tasks", tasks.findAll());
        forward("tasks/list", req, resp);
    }

    private void details(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Optional<Task> task = parseId(req.getParameter("id")).flatMap(tasks::findById);
        if (task.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Nie znaleziono zadania.");
            return;
        }
        req.setAttribute("task", task.get());
        forward("tasks/details", req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("subjects", subjects.findAll());
        forward("tasks/form", req, resp);
    }

    private void add(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String title = req.getParameter("title");
        String subjectId = req.getParameter("subjectId");
        String minutes = req.getParameter("estimatedMinutes");
        Map<String, String> errors = TaskValidator.validate(title, subjectId, minutes);
        Optional<Subject> subject = parseId(subjectId).flatMap(subjects::findById);

        // Poprawny format identyfikatora nie wystarcza: przedmiot musi istnieć.
        if (!errors.containsKey("subjectId") && subject.isEmpty()) {
            errors.put("subjectId", "Wybrany przedmiot nie istnieje.");
        }
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(req, resp);
            return;
        }

        Task task = new Task(title.strip(), subject.orElseThrow(), Integer.parseInt(minutes.strip()));
        tasks.save(task);
        // Zachowujemy licznik sesyjny z etapu 3.
        HttpSession session = req.getSession();
        synchronized (session) {
            Integer count = (Integer) session.getAttribute("addedCount");
            session.setAttribute("addedCount", count == null ? 1 : count + 1);
            session.setAttribute("lastTitle", task.getTitle());
        }
        resp.sendRedirect(req.getContextPath() + "/tasks");
    }

    private Optional<Long> parseId(String text) {
        try {
            long id = Long.parseLong(text == null ? "" : text.strip());
            return id > 0 ? Optional.of(id) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private void forward(String view, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }
}
