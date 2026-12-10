<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<div class="auth-wrap">
    <%@ include file="/WEB-INF/views/partials/auth-side.jspf" %>
    <div class="auth-main">
        <div class="auth-box">
            <h1>Регистрация</h1>
            <p class="muted">Уже в клубе? <a href="${ctx}/login">Войдите</a></p>

            <form class="form mt-3" method="post" action="${ctx}/register" novalidate data-validate>
                <input type="hidden" name="_csrf" value="${csrf}">
                <div class="field ${not empty errors.fullName ? 'has-error' : ''}">
                    <label for="fullName">Имя и фамилия</label>
                    <input class="input" id="fullName" name="fullName" required maxlength="60" value="${fn:escapeXml(param.fullName)}" placeholder="Алексей Смирнов" autocomplete="name">
                    <c:if test="${not empty errors.fullName}"><span class="error">${errors.fullName}</span></c:if>
                </div>
                <div class="form-row">
                    <div class="field ${not empty errors.nickname ? 'has-error' : ''}">
                        <label for="nickname">Никнейм</label>
                        <input class="input" id="nickname" name="nickname" required maxlength="20" pattern="[A-Za-zА-Яа-яЁё0-9_.\-]{3,20}" value="${fn:escapeXml(param.nickname)}" placeholder="RiverKing">
                        <c:if test="${not empty errors.nickname}"><span class="error">${errors.nickname}</span></c:if>
                    </div>
                    <div class="field ${not empty errors.city ? 'has-error' : ''}">
                        <label for="city">Город</label>
                        <input class="input" id="city" name="city" maxlength="40" value="${fn:escapeXml(param.city)}" placeholder="Санкт-Петербург">
                        <c:if test="${not empty errors.city}"><span class="error">${errors.city}</span></c:if>
                    </div>
                </div>
                <div class="form-row">
                    <div class="field ${not empty errors.email ? 'has-error' : ''}">
                        <label for="email">E-mail</label>
                        <input class="input" id="email" name="email" type="email" required value="${fn:escapeXml(param.email)}" placeholder="you@example.com" autocomplete="email">
                        <c:if test="${not empty errors.email}"><span class="error">${errors.email}</span></c:if>
                    </div>
                    <div class="field ${not empty errors.phone ? 'has-error' : ''}">
                        <label for="phone">Телефон</label>
                        <input class="input" id="phone" name="phone" type="tel" required value="${fn:escapeXml(param.phone)}" placeholder="+7 900 000-00-00" data-phone autocomplete="tel">
                        <c:if test="${not empty errors.phone}"><span class="error">${errors.phone}</span></c:if>
                    </div>
                </div>
                <div class="form-row">
                    <div class="field ${not empty errors.password ? 'has-error' : ''}">
                        <label for="password">Пароль</label>
                        <input class="input" id="password" name="password" type="password" required minlength="6" autocomplete="new-password" placeholder="Буквы и цифры">
                        <c:if test="${not empty errors.password}"><span class="error">${errors.password}</span></c:if>
                    </div>
                    <div class="field ${not empty errors.password2 ? 'has-error' : ''}">
                        <label for="password2">Повторите пароль</label>
                        <input class="input" id="password2" name="password2" type="password" required autocomplete="new-password">
                        <c:if test="${not empty errors.password2}"><span class="error">${errors.password2}</span></c:if>
                    </div>
                </div>
                <label class="check">
                    <input type="checkbox" name="adult" ${not empty param.adult ? 'checked' : ''}>
                    <span>Мне исполнилось 18 лет. Я согласен с <a href="${ctx}/rules" target="_blank">правилами клуба</a> и обработкой персональных данных.</span>
                </label>
                <c:if test="${not empty errors.adult}"><span class="error red small" style="margin-top:-10px">${errors.adult}</span></c:if>
                <button class="btn btn-primary btn-lg btn-block" type="submit">Создать аккаунт и получить 500 фишек</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
