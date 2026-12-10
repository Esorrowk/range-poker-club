<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="page-hero">
    <div class="container center">
        <div class="eyebrow">Клубные фишки</div>
        <h1>Пополнение баланса</h1>
        <p class="lead" style="margin-inline:auto">Фишки используются для турнирных взносов в клубах RANGE. Оплата картой или через СБП — фишки зачисляются мгновенно.</p>
        <c:if test="${not empty me}">
            <p class="mt-2"><span class="balance-pill" style="font-size:1rem"><svg class="chip-ico"><use href="${ic}#chip"/></svg>Ваш баланс: ${me.balanceText} фишек</span></p>
        </c:if>
    </div>
</section>

<section class="container">
    <div class="packages">
        <c:forEach var="p" items="${packages}">
            <%@ include file="/WEB-INF/views/partials/package-card.jspf" %>
        </c:forEach>
    </div>
</section>

<section class="section">
    <div class="container grid grid-3">
        <div class="card feature">
            <div class="icon"><svg><use href="${ic}#i-shield"/></svg></div>
            <h3>Безопасная оплата</h3>
            <p>Данные карты не хранятся на сервере клуба: в истории заказов видны только последние 4 цифры.</p>
        </div>
        <div class="card feature">
            <div class="icon"><svg><use href="${ic}#i-rocket"/></svg></div>
            <h3>Мгновенное зачисление</h3>
            <p>Фишки появляются на балансе сразу после оплаты — можно тут же регистрироваться на турнир.</p>
        </div>
        <div class="card feature">
            <div class="icon"><svg><use href="${ic}#i-info"/></svg></div>
            <h3>Не на деньги</h3>
            <p>Фишки — внутренняя единица клуба. Они не имеют денежной стоимости и не подлежат обратному обмену.</p>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
