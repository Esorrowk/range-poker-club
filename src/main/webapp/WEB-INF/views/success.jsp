<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section">
    <div class="container" style="max-width:760px">
        <div class="center">
            <div style="width:84px; height:84px; border-radius:50%; margin:0 auto 22px; display:grid; place-items:center; background:var(--green-soft); color:var(--green)">
                <svg width="42" height="42"><use href="${ic}#i-check"/></svg>
            </div>
            <h1 style="font-size:2rem">${tk.amountRub == 0 ? 'Билет ваш' : 'Оплата прошла успешно'}</h1>
            <p class="muted">Место за столом закреплено за вами. На входе назовите номер билета или никнейм.</p>
        </div>

        <div class="mt-3"><%@ include file="/WEB-INF/views/partials/ticket-card.jspf" %></div>

        <div style="display:flex; gap:12px; justify-content:center; flex-wrap:wrap" class="mt-3">
            <a class="btn btn-primary" href="${ctx}/cabinet/tickets">Мои билеты</a>
            <a class="btn btn-ghost" href="${ctx}/tournaments">К расписанию турниров</a>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
