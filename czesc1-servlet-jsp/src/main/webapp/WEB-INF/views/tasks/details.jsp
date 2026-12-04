<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Szczegóły pojedynczego zadania udostępnionego przez kontroler. --%>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<section class="card">
    <p class="eyebrow">Zadania / Szczegóły</p>
    <h1><c:out value="${requestScope.task.title}"/></h1>
    <dl class="details">
        <dt>Identyfikator</dt><dd><c:out value="${requestScope.task.id}"/></dd>
        <dt>Przedmiot</dt><dd><c:out value="${requestScope.task.subject.name}"/></dd>
        <dt>Czas wykonania</dt><dd><c:out value="${requestScope.task.estimatedMinutes}"/> min</dd>
        <dt>Status</dt><dd>${requestScope.task.completed ? 'Ukończone' : 'Do wykonania'}</dd>
    </dl>
    <a href="${pageContext.request.contextPath}/tasks">Powrót do listy</a>
</section>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
