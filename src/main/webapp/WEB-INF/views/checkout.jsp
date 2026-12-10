<%@ include file="/WEB-INF/views/partials/header.jspf" %>
<c:set var="m" value="${empty method ? 'CARD' : method}"/>

<section class="section-sm">
    <div class="container">
        <a class="muted small" href="${ctx}/chips">← Все пакеты</a>
        <h1 class="mt-2" style="font-size:2.2rem">Оформление заказа</h1>

        <div class="grid grid-side mt-3">
            <form class="card form" method="post" action="${ctx}/chips/checkout" id="payForm" novalidate>
                <input type="hidden" name="_csrf" value="${csrf}">
                <input type="hidden" name="package" value="${pkg.id}">

                <div class="notice"><svg><use href="${ic}#i-info"/></svg>
                    <span><b>Учебный демо-режим.</b> Реальное списание денег не производится. Для проверки используйте тестовую карту
                        <b>4242 4242 4242 4242</b>, любой будущий срок и любой CVC.</span></div>

                <c:if test="${not empty errors.form}"><div class="flash error" style="animation:none"><c:out value="${errors.form}"/></div></c:if>

                <div class="field">
                    <label>Способ оплаты</label>
                    <div class="pay-methods">
                        <div class="pay-method">
                            <input type="radio" name="method" id="mCard" value="CARD" ${m == 'CARD' ? 'checked' : ''}>
                            <label for="mCard"><svg><use href="${ic}#i-card"/></svg>Банковская карта</label>
                        </div>
                        <div class="pay-method">
                            <input type="radio" name="method" id="mSbp" value="SBP" ${m == 'SBP' ? 'checked' : ''}>
                            <label for="mSbp"><svg><use href="${ic}#i-qr"/></svg>СБП</label>
                        </div>
                    </div>
                </div>

                <div id="cardFields" ${m == 'SBP' ? 'hidden' : ''}>
                    <div class="bank-card">
                        <div style="display:flex; justify-content:space-between; align-items:center">
                            <div class="emv"></div>
                            <svg width="40" height="40"><use href="${ic}#chip"/></svg>
                        </div>
                        <div class="num" id="cardPreview">•••• •••• •••• ••••</div>
                        <div class="row">
                            <div>Владелец<b id="holderPreview">IVAN PETROV</b></div>
                            <div style="text-align:right">Срок<b id="expPreview">ММ/ГГ</b></div>
                        </div>
                    </div>
                    <div class="form">
                        <div class="field ${not empty errors.card ? 'has-error' : ''}">
                            <label for="card">Номер карты</label>
                            <input class="input mono" id="card" name="card" inputmode="numeric" autocomplete="off" placeholder="0000 0000 0000 0000" maxlength="23">
                            <c:if test="${not empty errors.card}"><span class="error">${errors.card}</span></c:if>
                        </div>
                        <div class="form-row">
                            <div class="field ${not empty errors.expiry ? 'has-error' : ''}">
                                <label for="expiry">Срок действия</label>
                                <input class="input mono" id="expiry" name="expiry" placeholder="ММ/ГГ" maxlength="5" autocomplete="off">
                                <c:if test="${not empty errors.expiry}"><span class="error">${errors.expiry}</span></c:if>
                            </div>
                            <div class="field ${not empty errors.cvc ? 'has-error' : ''}">
                                <label for="cvc">CVC</label>
                                <input class="input mono" id="cvc" name="cvc" type="password" inputmode="numeric" placeholder="•••" maxlength="3" autocomplete="off">
                                <c:if test="${not empty errors.cvc}"><span class="error">${errors.cvc}</span></c:if>
                            </div>
                        </div>
                        <div class="field ${not empty errors.holder ? 'has-error' : ''}">
                            <label for="holder">Имя владельца</label>
                            <input class="input" id="holder" name="holder" placeholder="IVAN PETROV" autocomplete="off" style="text-transform:uppercase">
                            <c:if test="${not empty errors.holder}"><span class="error">${errors.holder}</span></c:if>
                        </div>
                    </div>
                </div>

                <div id="sbpFields" ${m == 'SBP' ? '' : 'hidden'}>
                    <div class="card center" style="background:rgba(0,0,0,.2)">
                        <svg width="140" height="140" style="margin:0 auto 14px; color:var(--text)"><use href="${ic}#i-qr"/></svg>
                        <p class="muted small mb-0">После нажатия «Оплатить» откроется приложение вашего банка для подтверждения платежа.
                            В демо-режиме платёж подтверждается автоматически.</p>
                    </div>
                </div>

                <label class="check ${not empty errors.agree ? 'red' : ''}">
                    <input type="checkbox" name="agree">
                    <span>Я понимаю, что фишки являются внутренней единицей клуба, не имеют денежной стоимости и не обмениваются на деньги.
                        Согласен с <a href="${ctx}/rules" target="_blank">правилами клуба</a>.</span>
                </label>
                <c:if test="${not empty errors.agree}"><span class="error red small" style="margin-top:-10px">${errors.agree}</span></c:if>

                <button class="btn btn-primary btn-lg btn-block" type="submit">
                    <svg width="18" height="18"><use href="${ic}#i-lock"/></svg>Оплатить ${pkg.priceText}</button>
            </form>

            <aside class="card summary">
                <svg width="64" height="64" style="margin-bottom:16px"><use href="${ic}#${pkg.popular ? 'chip' : 'chip-red'}"/></svg>
                <span class="muted small">Пакет</span>
                <h2 style="font-size:1.6rem">«<c:out value="${pkg.name}"/>»</h2>
                <p class="muted small"><c:out value="${pkg.description}"/></p>
                <div class="summary-line"><span>Фишки</span><b>${pkg.chipsText}</b></div>
                <div class="summary-line"><span>Бонус</span><b class="green">+${pkg.bonusText}</b></div>
                <div class="summary-line"><span>Будет зачислено</span><b class="gold">${pkg.totalChipsText}</b></div>
                <div class="summary-line"><span>Баланс после оплаты</span><b>${balanceAfter}</b></div>
                <div class="summary-total"><span class="muted">К оплате</span><b>${pkg.priceText}</b></div>
            </aside>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
