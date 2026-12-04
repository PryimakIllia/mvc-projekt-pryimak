<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Formularz korzysta z listy przedmiotów i błędów przekazanych w atrybutach żądania. --%>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<section class="card">
    <p class="eyebrow">Zadania / Nowe zadanie</p>
    <h1>Dodaj zadanie</h1>
    <p>Wybierz przedmiot z listy. Zadanie będzie dostępne do następnego restartu aplikacji.</p>
    <c:if test="${not empty requestScope.errors}">
        <p class="alert" role="alert">Popraw dane. Liczba błędów: ${requestScope.errors.size()}.</p>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/tasks/add" accept-charset="UTF-8">
        <div class="field">
            <label for="title">Nazwa zadania</label>
            <input id="title" name="title" value="<c:out value='${param.title}'/>"
                   aria-invalid="${not empty requestScope.errors.title}" aria-describedby="title-error">
            <span id="title-error" class="error"><c:out value="${requestScope.errors.title}"/></span>
        </div>
        <div class="field">
            <label for="subjectId">Przedmiot</label>
            <select id="subjectId" name="subjectId" aria-invalid="${not empty requestScope.errors.subjectId}" aria-describedby="subject-error">
                <option value="">-- wybierz przedmiot --</option>
                <c:forEach items="${requestScope.subjects}" var="subject">
                    <option value="${subject.id}" ${param.subjectId eq subject.id.toString() ? 'selected' : ''}><c:out value="${subject.name}"/></option>
                </c:forEach>
            </select>
            <span id="subject-error" class="error"><c:out value="${requestScope.errors.subjectId}"/></span>
        </div>
        <div class="field">
            <label for="estimatedMinutes">Czas wykonania w minutach</label>
            <input id="estimatedMinutes" name="estimatedMinutes" inputmode="numeric"
                   value="<c:out value='${param.estimatedMinutes}'/>" aria-invalid="${not empty requestScope.errors.estimatedMinutes}"
                   aria-describedby="minutes-hint minutes-error">
            <span id="minutes-hint" class="hint">Podaj liczbę całkowitą od 1 do 1440.</span>
            <span id="minutes-error" class="error"><c:out value="${requestScope.errors.estimatedMinutes}"/></span>
        </div>
        <button type="submit">Zapisz zadanie</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/tasks">Powrót do listy</a></p>
</section>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
