<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Lista otrzymuje zadania od kontrolera. Relacja jest dostępna przez task.subject. --%>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<section class="card">
    <p class="eyebrow">Planowanie nauki</p>
    <h1>Twoje zadania</h1>
    <p>Wybierz zadanie, aby zobaczyć szczegóły, lub dodaj nowe.</p>
    <div class="table-wrap">
        <table>
            <thead><tr><th>Nazwa</th><th>Przedmiot</th><th>Czas</th><th>Akcja</th></tr></thead>
            <tbody>
            <c:forEach items="${requestScope.tasks}" var="task">
                <tr>
                    <td><c:out value="${task.title}"/></td>
                    <td><c:out value="${task.subject.name}"/></td>
                    <td><c:out value="${task.estimatedMinutes}"/> min</td>
                    <td><a href="${pageContext.request.contextPath}/tasks/details?id=${task.id}">Szczegóły</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
    <c:if test="${empty requestScope.tasks}"><p>Brak zadań do wyświetlenia.</p></c:if>
    <a class="button" href="${pageContext.request.contextPath}/tasks/add">Dodaj zadanie</a>
    <p class="hint">Dane są przechowywane w pamięci serwera i resetują się po restarcie aplikacji.</p>
</section>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
