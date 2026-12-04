<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Szczegóły z bezpiecznym wyświetlaniem danych i wyborem statusu przez c:choose. --%>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:url var="listUrl" value="/tasks"/>
<c:url var="editUrl" value="/tasks/edit"><c:param name="id" value="${requestScope.task.id}"/></c:url>
<section class="card">
    <p class="eyebrow">Zadania / Szczegóły</p>
    <h1><c:out value="${requestScope.task.title}"/></h1>
    <dl class="details">
        <dt>Identyfikator</dt><dd><c:out value="${requestScope.task.id}"/></dd>
        <dt>Przedmiot</dt><dd><c:out value="${requestScope.task.subject.name}"/></dd>
        <dt>Czas wykonania</dt><dd><c:out value="${requestScope.task.estimatedMinutes}"/> min</dd>
        <dt>Status</dt><dd><c:choose>
            <c:when test="${requestScope.task.completed}">Ukończone</c:when>
            <c:otherwise>Do wykonania</c:otherwise>
        </c:choose></dd>
    </dl>
    <a class="button" href="${editUrl}">Edytuj</a>
    <a href="${listUrl}">Powrót do listy</a>
</section>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
