<%@ page isErrorPage="true" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="title" value="${code == 404 ? 'Страница не найдена' : (code == 403 ? 'Доступ запрещён' : 'Ошибка')}" scope="request"/>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="error-page">
    <div>
        <div class="error-cards">
            <div class="pcard"><div class="rank">${code == 404 ? '4' : (code == 403 ? '4' : '5')}</div><div class="suit-lg">♠</div></div>
            <div class="pcard red"><div class="rank">${code == 404 ? '0' : (code == 403 ? '0' : '0')}</div><div class="suit-lg">♥</div></div>
            <div class="pcard"><div class="rank">${code == 404 ? '4' : (code == 403 ? '3' : '0')}</div><div class="suit-lg">♣</div></div>
        </div>
        <h1 style="font-size:2.2rem">${title}</h1>
        <p class="muted" style="max-width:480px; margin-inline:auto">
            <c:choose>
                <c:when test="${code == 404}">Похоже, эта раздача уже сыграна. Страница не существует или была перемещена.</c:when>
                <c:when test="${code == 403 && not empty requestScope['jakarta.servlet.error.message']}"><c:out value="${requestScope['jakarta.servlet.error.message']}"/></c:when>
                <c:otherwise>Что-то пошло не так. Попробуйте ещё раз чуть позже.</c:otherwise>
            </c:choose>
        </p>
        <a class="btn btn-primary mt-2" href="${ctx}/">На главную</a>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
