<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<div class="auth-wrap">
    <%@ include file="/WEB-INF/views/partials/auth-side.jspf" %>
    <div class="auth-main">
        <div class="auth-box">
            <h1>Вход в клуб</h1>
            <p class="muted">Нет аккаунта? <a href="${ctx}/register">Зарегистрируйтесь</a></p>

            <form class="form mt-3" method="post" action="${ctx}/login" novalidate>
                <input type="hidden" name="_csrf" value="${csrf}">
                <input type="hidden" name="next" value="${fn:escapeXml(next)}">
                <c:if test="${not empty error}">
                    <div class="flash error" style="animation:none"><svg><use href="${ic}#i-alert"/></svg>${error}</div>
                </c:if>
                <div class="field">
                    <label for="email">E-mail</label>
                    <input class="input" id="email" name="email" type="email" autocomplete="email" required value="${fn:escapeXml(email)}" placeholder="you@example.com" autofocus>
                </div>
                <div class="field">
                    <label for="password">Пароль</label>
                    <input class="input" id="password" name="password" type="password" autocomplete="current-password" required placeholder="••••••••">
                </div>
                <button class="btn btn-primary btn-lg btn-block" type="submit">Войти</button>
            </form>

            <div class="demo-hint">
                <b>Демо-доступ для проверки:</b><br>
                Игрок — <code>player@range.club</code> / <code>player123</code><br>
                Администратор — <code>admin@range.club</code> / <code>admin123</code>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
