<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="page-hero">
    <div class="container">
        <div class="eyebrow">Контакты</div>
        <h1>Приходите за стол</h1>
        <p class="lead">Флагманский клуб RANGE находится в самом центре Санкт-Петербурга — в двух минутах от метро «Маяковская».</p>
    </div>
</section>

<section class="container grid grid-2" style="gap:24px; align-items:stretch">
    <div class="card" style="display:grid; gap:26px; align-content:start">
        <div class="contact-big">
            <span class="muted small">Телефон клуба</span>
            <a href="tel:+78125550188">+7 (812) 555-01-88</a>
        </div>
        <div class="contact-big">
            <span class="muted small">Почта</span>
            <a href="mailto:hello@range.club">hello@range.club</a>
        </div>
        <div class="grid grid-2" style="gap:18px">
            <div><span class="muted small">Адрес</span><p class="mb-0"><b>Невский проспект, 88, 2 этаж</b><br><span class="muted">м. Маяковская</span></p></div>
            <div><span class="muted small">Часы работы</span><p class="mb-0"><b>Ежедневно 16:00–02:00</b><br><span class="muted">Турниры с 19:00</span></p></div>
            <div><span class="muted small">Франшиза</span><p class="mb-0"><a href="mailto:franchise@range.club">franchise@range.club</a></p></div>
            <div><span class="muted small">Корпоративы</span><p class="mb-0"><a href="mailto:events@range.club">events@range.club</a></p></div>
        </div>
        <div class="socials"><a href="#">TG</a><a href="#">VK</a><a href="#">YT</a></div>
        <div class="tiny dim" style="border-top:1px solid var(--line); padding-top:16px">
            ООО «Рэйндж Клаб» · ИНН 7840000000 · ОГРН 1267800000000<br>
            191025, г. Санкт-Петербург, Невский пр., д. 88, лит. А, пом. 2-Н
        </div>
    </div>
    <div class="map" aria-label="Схема проезда">
        <svg class="roads" viewBox="0 0 600 420" preserveAspectRatio="none">
            <path d="M-20 250 L620 170" stroke="rgba(230,188,99,.35)" stroke-width="16"/>
            <path d="M-20 250 L620 170" stroke="rgba(10,12,15,.8)" stroke-width="2" stroke-dasharray="12 10"/>
            <path d="M330 -20 L360 440" stroke="rgba(255,255,255,.12)" stroke-width="10"/>
            <path d="M120 -20 L160 440" stroke="rgba(255,255,255,.08)" stroke-width="8"/>
            <path d="M480 -20 L520 440" stroke="rgba(255,255,255,.08)" stroke-width="8"/>
            <path d="M-20 90 L620 40" stroke="rgba(255,255,255,.06)" stroke-width="6"/>
            <path d="M-20 380 L620 330" stroke="rgba(255,255,255,.06)" stroke-width="6"/>
            <circle cx="390" cy="212" r="10" fill="#c42b36"/><text x="404" y="238" fill="rgba(255,255,255,.55)" font-size="12" font-family="Manrope">М Маяковская</text>
        </svg>
        <span class="label" style="left:24px; top:200px">Невский проспект</span>
        <span class="label" style="left:350px; top:30px; writing-mode:vertical-rl">ул. Марата</span>
        <div class="pin"><svg><use href="${ic}#i-pin-fill"/></svg><span>RANGE · Невский, 88</span></div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-head"><div class="eyebrow">Адреса</div><h2>Клубы сети</h2></div>
        <div class="grid grid-3">
            <c:forEach var="cl" items="${clubs}">
                <div class="card club-card">
                    <div style="display:flex; justify-content:space-between; gap:10px; align-items:center">
                        <h3 class="mb-0"><c:out value="${cl.city}"/></h3>
                        <c:choose>
                            <c:when test="${cl.main}"><span class="badge badge-gold">Флагман</span></c:when>
                            <c:when test="${cl.franchise}"><span class="badge badge-blue">Франшиза</span></c:when>
                            <c:otherwise><span class="badge">Клуб RANGE</span></c:otherwise>
                        </c:choose>
                    </div>
                    <div class="line"><svg><use href="${ic}#i-pin"/></svg><c:out value="${cl.address}"/></div>
                    <div class="line"><svg><use href="${ic}#i-phone"/></svg><a href="tel:${cl.phoneHref}"><c:out value="${cl.phone}"/></a></div>
                    <div class="line"><svg><use href="${ic}#i-clock"/></svg><c:out value="${cl.hours}"/></div>
                </div>
            </c:forEach>
        </div>
    </div>
</section>

<section class="section" style="padding-top:0" id="form">
    <div class="container grid grid-2" style="gap:40px; align-items:start">
        <div>
            <div class="eyebrow">Обратная связь</div>
            <h2>Напишите нам</h2>
            <p class="muted">Вопросы о турнирах, корпоративные мероприятия, сотрудничество — ответим в течение дня.</p>
            <div class="notice gold mt-3"><svg><use href="${ic}#i-info"/></svg>
                <span>Корпоративный турнир «под ключ»: от 10 до 120 участников, дилеры, кубки и фотограф. Укажите тему «Корпоратив».</span></div>
        </div>
        <form class="card form" method="post" action="${ctx}/contacts" novalidate>
            <input type="hidden" name="_csrf" value="${csrf}">
            <div class="form-row">
                <div class="field ${not empty errors.name ? 'has-error' : ''}">
                    <label for="cName">Имя</label>
                    <input class="input" id="cName" name="name" value="${fn:escapeXml(not empty param.name ? param.name : me.fullName)}">
                    <c:if test="${not empty errors.name}"><span class="error">${errors.name}</span></c:if>
                </div>
                <div class="field ${not empty errors.email ? 'has-error' : ''}">
                    <label for="cEmail">E-mail</label>
                    <input class="input" id="cEmail" name="email" type="email" value="${fn:escapeXml(not empty param.email ? param.email : me.email)}">
                    <c:if test="${not empty errors.email}"><span class="error">${errors.email}</span></c:if>
                </div>
            </div>
            <div class="field ${not empty errors.topic ? 'has-error' : ''}">
                <label for="cTopic">Тема</label>
                <select class="input" id="cTopic" name="topic">
                    <c:forEach var="tp" items="Турниры,Билеты и оплата,Корпоратив,Сотрудничество,Другое">
                        <option ${param.topic == tp ? 'selected' : ''}>${tp}</option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors.topic}"><span class="error">${errors.topic}</span></c:if>
            </div>
            <div class="field ${not empty errors.message ? 'has-error' : ''}">
                <label for="cMsg">Сообщение</label>
                <textarea class="input" id="cMsg" name="message" maxlength="2000"><c:out value="${param.message}"/></textarea>
                <c:if test="${not empty errors.message}"><span class="error">${errors.message}</span></c:if>
            </div>
            <button class="btn btn-primary btn-lg btn-block">Отправить</button>
        </form>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
