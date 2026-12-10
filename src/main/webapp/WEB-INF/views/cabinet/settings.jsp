<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <%@ include file="/WEB-INF/views/partials/cabinet-head.jspf" %>

        <div class="grid grid-2" style="align-items:start">
            <form class="card form" method="post" action="${ctx}/cabinet/settings" novalidate>
                <input type="hidden" name="_csrf" value="${csrf}">
                <h3>Профиль игрока</h3>
                <div class="field ${not empty errors.fullName ? 'has-error' : ''}">
                    <label for="fullName">Имя и фамилия</label>
                    <input class="input" id="fullName" name="fullName" maxlength="60" value="${fn:escapeXml(empty errors ? me.fullName : param.fullName)}">
                    <c:if test="${not empty errors.fullName}"><span class="error">${errors.fullName}</span></c:if>
                </div>
                <div class="form-row">
                    <div class="field ${not empty errors.nickname ? 'has-error' : ''}">
                        <label for="nickname">Никнейм</label>
                        <input class="input" id="nickname" name="nickname" maxlength="20" value="${fn:escapeXml(empty errors ? me.nickname : param.nickname)}">
                        <c:if test="${not empty errors.nickname}"><span class="error">${errors.nickname}</span></c:if>
                    </div>
                    <div class="field ${not empty errors.city ? 'has-error' : ''}">
                        <label for="city">Город</label>
                        <input class="input" id="city" name="city" maxlength="40" value="${fn:escapeXml(empty errors ? me.city : param.city)}">
                        <c:if test="${not empty errors.city}"><span class="error">${errors.city}</span></c:if>
                    </div>
                </div>
                <div class="form-row">
                    <div class="field ${not empty errors.phone ? 'has-error' : ''}">
                        <label for="phone">Телефон</label>
                        <input class="input" id="phone" name="phone" data-phone value="${fn:escapeXml(empty errors ? me.phone : param.phone)}">
                        <c:if test="${not empty errors.phone}"><span class="error">${errors.phone}</span></c:if>
                    </div>
                    <div class="field">
                        <label for="email">E-mail</label>
                        <input class="input" id="email" value="${fn:escapeXml(me.email)}" readonly>
                        <div class="hint">E-mail используется для входа и не меняется</div>
                    </div>
                </div>
                <button class="btn btn-primary">Сохранить изменения</button>
            </form>

            <form class="card form" method="post" action="${ctx}/cabinet/password" novalidate>
                <input type="hidden" name="_csrf" value="${csrf}">
                <h3>Смена пароля</h3>
                <div class="field ${not empty pwErrors.current ? 'has-error' : ''}">
                    <label for="current">Текущий пароль</label>
                    <input class="input" id="current" name="current" type="password" autocomplete="current-password">
                    <c:if test="${not empty pwErrors.current}"><span class="error">${pwErrors.current}</span></c:if>
                </div>
                <div class="field ${not empty pwErrors.newPassword ? 'has-error' : ''}">
                    <label for="newPassword">Новый пароль</label>
                    <input class="input" id="newPassword" name="newPassword" type="password" autocomplete="new-password">
                    <c:if test="${not empty pwErrors.newPassword}"><span class="error">${pwErrors.newPassword}</span></c:if>
                </div>
                <div class="field ${not empty pwErrors.newPassword2 ? 'has-error' : ''}">
                    <label for="newPassword2">Повторите новый пароль</label>
                    <input class="input" id="newPassword2" name="newPassword2" type="password" autocomplete="new-password">
                    <c:if test="${not empty pwErrors.newPassword2}"><span class="error">${pwErrors.newPassword2}</span></c:if>
                </div>
                <button class="btn btn-ghost">Изменить пароль</button>
                <div class="notice"><svg><use href="${ic}#i-shield"/></svg>
                    <span>Пароль хранится в виде хеша PBKDF2 с солью — даже администратор клуба не может его увидеть.</span></div>
            </form>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
