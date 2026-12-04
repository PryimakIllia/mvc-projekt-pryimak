<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Widok strony startowej. Przykłady nagłówka żądania i operatorów EL. --%>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:url var="infoUrl" value="/info"><c:param name="przedmiot" value="MVC"/><c:param name="tag" value="java"/><c:param name="tag" value="tomcat"/></c:url>
<c:url var="forwardUrl" value="/forward-demo"><c:param name="tag" value="java"/></c:url>
<section class="card">
    <p class="eyebrow">Planowanie nauki</p>
    <h1>Twój plan nauki</h1>
    <p>Przeglądaj zadania, zobacz szczegóły i dodawaj nowe do wybranego przedmiotu.</p>
    <a class="button" href="<c:url value='/tasks'/>">Zobacz zadania</a>
</section>
<section class="card">
    <h2>Formularz powitalny</h2>
    <form method="post" action="<c:url value='/start'/>" accept-charset="UTF-8">
        <label for="name">Jak masz na imię?</label>
        <input id="name" name="name" required maxlength="80" autocomplete="given-name">
        <button type="submit">Przywitaj się</button>
    </form>
    <p><a href="<c:url value='/start'/>">Sprawdź odpowiedź GET</a></p>
</section>
<section class="card">
    <h2>Informacje techniczne</h2>
    <p>Kontekst aplikacji: <code><c:out value="${pageContext.request.contextPath}"/></code></p>
    <p>Twoja przeglądarka: <c:out value="${header['User-Agent']}" default="Brak nagłówka"/></p>
    <p>Operatory EL: 2 + 3 = ${2 + 3}; 10 &gt; 3: ${10 gt 3}.</p>
    <ul>
        <li><a href="${infoUrl}">Parametry żądania</a></li>
        <li><a href="<c:url value='/lifecycle'/>">Cykl życia servletu</a></li>
        <li><a href="${forwardUrl}">Przekazanie przez forward</a></li>
    </ul>
</section>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
