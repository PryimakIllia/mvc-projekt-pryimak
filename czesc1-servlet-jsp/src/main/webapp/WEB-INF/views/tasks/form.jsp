<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Jeden formularz do dodawania i edycji. Mapa form zachowuje POST, także puste wartości. --%>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:url var="listUrl" value="/tasks"/>
<c:choose>
    <c:when test="${requestScope.editing}">
        <c:url var="actionUrl" value="/tasks/edit"/>
        <c:set var="formHeading" value="Edytuj zadanie"/>
    </c:when>
    <c:otherwise>
        <c:url var="actionUrl" value="/tasks/add"/>
        <c:set var="formHeading" value="Dodaj zadanie"/>
    </c:otherwise>
</c:choose>
<section class="card">
    <p class="eyebrow">Planowanie nauki / Formularz</p>
    <h1><c:out value="${formHeading}"/></h1>
    <c:if test="${not empty requestScope.errors}">
        <p class="alert" role="alert">Popraw dane. Liczba błędów: ${requestScope.errors.size()}.</p>
    </c:if>
    <form method="post" action="${actionUrl}" accept-charset="UTF-8">
        <c:if test="${requestScope.editing}"><input type="hidden" name="id" value="${requestScope.taskId}"></c:if>
        <div class="field">
            <label for="title">Nazwa zadania</label>
            <input id="title" name="title" value="<c:out value='${requestScope.form.title}'/>"
                   aria-invalid="${not empty requestScope.errors.title}" aria-describedby="title-error">
            <span id="title-error" class="error"><c:out value="${requestScope.errors.title}"/></span>
        </div>
        <div class="field">
            <label for="subjectId">Przedmiot</label>
            <select id="subjectId" name="subjectId" aria-invalid="${not empty requestScope.errors.subjectId}" aria-describedby="subject-error">
                <option value="">-- wybierz przedmiot --</option>
                <c:forEach items="${requestScope.subjects}" var="subject">
                    <option value="${subject.id}" ${requestScope.form.subjectId eq subject.id.toString() ? 'selected' : ''}><c:out value="${subject.name}"/></option>
                </c:forEach>
            </select>
            <span id="subject-error" class="error"><c:out value="${requestScope.errors.subjectId}"/></span>
        </div>
        <div class="field">
            <label for="estimatedMinutes">Czas wykonania w minutach</label>
            <input id="estimatedMinutes" name="estimatedMinutes" inputmode="numeric"
                   value="<c:out value='${requestScope.form.estimatedMinutes}'/>" aria-invalid="${not empty requestScope.errors.estimatedMinutes}"
                   aria-describedby="minutes-hint minutes-error">
            <span id="minutes-hint" class="hint">Liczba całkowita od 1 do 1440.</span>
            <span id="minutes-error" class="error"><c:out value="${requestScope.errors.estimatedMinutes}"/></span>
        </div>
        <label class="checkbox-label"><input type="checkbox" name="completed" value="true"
               ${requestScope.form.completed eq 'true' ? 'checked' : ''}> Ukończone</label>
        <button type="submit">Zapisz zadanie</button>
        <a href="${listUrl}">Anuluj</a>
    </form>
</section>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
