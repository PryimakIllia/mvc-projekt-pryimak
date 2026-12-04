package pl.merito.studyplanner.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import pl.merito.studyplanner.model.Subject;
import pl.merito.studyplanner.model.Task;
import pl.merito.studyplanner.repository.SubjectRepository;
import pl.merito.studyplanner.repository.TaskRepository;

@WebListener
public class AppInitializer implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        SubjectRepository subjects = new SubjectRepository();
        TaskRepository tasks = new TaskRepository();

        Subject mvc = subjects.save(new Subject("Programowanie aplikacji MVC"));
        Subject databases = subjects.save(new Subject("Bazy danych"));
        subjects.save(new Subject("Język angielski"));
        tasks.save(new Task("Przygotować widoki JSP", mvc, 45));
        tasks.save(new Task("Powtórzyć wzorzec MVC", mvc, 30));
        tasks.save(new Task("Przećwiczyć zapytania SQL", databases, 60));

        ServletContext ctx = event.getServletContext();
        ctx.setAttribute("subjectRepository", subjects);
        ctx.setAttribute("taskRepository", tasks);
        ctx.log("AppInitializer: utworzono 3 przedmioty i 3 zadania przykładowe.");
    }
}
