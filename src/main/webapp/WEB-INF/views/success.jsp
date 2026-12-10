<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section">
    <div class="container" style="max-width:640px">
        <div class="card center" style="padding:50px 40px">
            <div style="width:84px; height:84px; border-radius:50%; margin:0 auto 22px; display:grid; place-items:center; background:var(--green-soft); color:var(--green)">
                <svg width="42" height="42"><use href="${ic}#i-check"/></svg>
            </div>
            <h1 style="font-size:2rem">Оплата прошла успешно</h1>
            <p class="muted">Фишки уже на вашем балансе. Можно регистрироваться на турниры!</p>

            <div class="mt-3" style="text-align:left">
                <div class="summary-line"><span>Номер заказа</span><b class="mono">${order.number}</b></div>
                <div class="summary-line"><span>Пакет</span><b><c:out value="${order.packageName}"/></b></div>
                <div class="summary-line"><span>Зачислено</span><b class="gold">+${order.chipsText} фишек</b></div>
                <div class="summary-line"><span>Оплата</span><b>${order.paymentLabel}</b></div>
                <div class="summary-line"><span>Сумма</span><b>${order.amountText}</b></div>
                <div class="summary-line" style="border:0"><span>Текущий баланс</span><b class="gold">${me.balanceText} фишек</b></div>
            </div>

            <div style="display:flex; gap:12px; justify-content:center; flex-wrap:wrap" class="mt-3">
                <a class="btn btn-primary" href="${ctx}/tournaments">К расписанию турниров</a>
                <a class="btn btn-ghost" href="${ctx}/cabinet/wallet">История заказов</a>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
