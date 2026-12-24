<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="page-hero">
    <div class="container">
        <div class="eyebrow">Расписание</div>
        <h1>Турниры RANGE</h1>
        <p class="lead">Выберите турнир и купите билет онлайн — место за столом сразу закрепится за вами. Вернуть билет можно до начала турнира.</p>
    </div>
</section>

<section class="container">
    <div class="section-row" style="margin-bottom:24px">
        <div class="filters">
            <a href="${ctx}/tournaments" class="${empty format ? 'active' : ''}">Все</a>
            <a href="${ctx}/tournaments?format=FREEZEOUT" class="${format == 'FREEZEOUT' ? 'active' : ''}">Freezeout</a>
            <a href="${ctx}/tournaments?format=KNOCKOUT" class="${format == 'KNOCKOUT' ? 'active' : ''}">Knockout</a>
            <a href="${ctx}/tournaments?format=DEEPSTACK" class="${format == 'DEEPSTACK' ? 'active' : ''}">Deepstack</a>
            <a href="${ctx}/tournaments?format=TURBO" class="${format == 'TURBO' ? 'active' : ''}">Turbo</a>
        </div>
        <span class="muted small">Найдено турниров: ${fn:length(tournaments)}</span>
    </div>

    <div class="t-list">
        <c:forEach var="t" items="${tournaments}">
            <%@ include file="/WEB-INF/views/partials/tournament-row.jspf" %>
        </c:forEach>
    </div>
    <c:if test="${empty tournaments}">
        <div class="card empty">
            <svg><use href="${ic}#i-calendar"/></svg>
            <p>Турниров этого формата пока нет в расписании.</p>
            <a class="btn btn-ghost btn-sm" href="${ctx}/tournaments">Показать все</a>
        </div>
    </c:if>
</section>

<section class="section">
    <div class="container">
        <div class="section-head">
            <div class="eyebrow">Архив</div>
            <h2>Недавно завершённые</h2>
        </div>
        <div class="grid grid-3">
            <c:forEach var="t" items="${finished}">
                <a class="card card-hover" href="${ctx}/tournaments/view?id=${t.id}" style="color:inherit">
                    <div class="card-title">
                        <span class="badge">${t.startDate}</span>
                        <span class="badge badge-gold">${t.formatLabel}</span>
                    </div>
                    <h3><c:out value="${t.title}"/></h3>
                    <p class="muted small mb-0">${t.registeredCount} участников · билет: ${t.priceText}</p>
                    <p class="gold small mt-1 mb-0">Смотреть результаты →</p>
                </a>
            </c:forEach>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
