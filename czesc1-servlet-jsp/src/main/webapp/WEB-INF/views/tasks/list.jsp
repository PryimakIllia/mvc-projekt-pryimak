<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Lista, wyszukiwanie i formularze usuwania przez POST. Wszystkie dane tekstowe są kodowane. --%>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:url var="listUrl" value="/tasks"/>
<c:url var="addUrl" value="/tasks/add"/>
<c:url var="deleteUrl" value="/tasks/delete"/>
<section class="card">
    <p class="eyebrow">Planowanie nauki</p>
    <h1>Twoje zadania</h1>
    <form method="get" action="${listUrl}" class="search-form">
        <label for="q">Szukaj po nazwie zadania lub przedmiotu</label>
        <div class="search-row">
            <input id="q" name="q" value="<c:out value='${param.q}'/>" placeholder="Np. MVC lub SQL">
            <button type="submit">Szukaj</button>
            <a href="${listUrl}">Wyczyść</a>
        </div>
    </form>
    <c:if test="${empty requestScope.tasks}">
        <p role="status">Brak zadań spełniających kryteria.</p>
    </c:if>
    <c:if test="${not empty requestScope.tasks}">
        <div class="table-wrap">
        <table>
            <thead><tr><th>#</th><th>Nazwa</th><th>Przedmiot</th><th>Czas</th><th>Status</th><th>Akcje</th></tr></thead>
            <tbody>
            <c:forEach items="${requestScope.tasks}" var="task" varStatus="st">
                <c:url var="detailsUrl" value="/tasks/details"><c:param name="id" value="${task.id}"/></c:url>
                <c:url var="editUrl" value="/tasks/edit"><c:param name="id" value="${task.id}"/></c:url>
                <tr>
                    <td>${st.count}</td>
                    <td><c:out value="${task.title}"/></td>
                    <td><c:out value="${task.subject.name}"/></td>
                    <td><c:out value="${task.estimatedMinutes}"/> min</td>
                    <td><c:choose>
                        <c:when test="${task.completed}"><span class="ok">Ukończone</span></c:when>
                        <c:otherwise><span class="pending">Do wykonania</span></c:otherwise>
                    </c:choose></td>
                    <td class="actions">
                        <a href="${detailsUrl}">Szczegóły</a>
                        <a href="${editUrl}">Edytuj</a>
                        <form method="post" action="${deleteUrl}" class="inline" onsubmit="return confirm('Usunąć zadanie?')">
                            <input type="hidden" name="id" value="${task.id}">
                            <button type="submit" class="danger">Usuń</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </c:if>
    <a class="button" href="${addUrl}">Dodaj zadanie</a>
    <p class="hint">Dane są przechowywane w pamięci serwera i resetują się po restarcie aplikacji.</p>
</section>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
