<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="page-hero" style="padding-bottom:20px">
    <div class="container">
        <a class="muted small" href="${ctx}/tournaments">← Все турниры</a>
        <div class="t-hero-card mt-2">
            <div style="display:flex; gap:10px; flex-wrap:wrap; margin-bottom:18px">
                <span class="badge badge-gold">${t.formatLabel}</span>
                <span class="badge ${t.open ? (t.full ? 'badge-red' : 'badge-green') : ''} badge-dot">${t.statusLabel}</span>
            </div>
            <h1 style="font-size:clamp(1.8rem,4vw,2.8rem)"><c:out value="${t.title}"/></h1>
            <p class="lead muted" style="max-width:720px"><c:out value="${t.description}"/></p>

            <div class="kv">
                <div><span>Начало</span><b>${t.startText}</b></div>
                <div><span>Билет</span><b class="gold">${t.priceText}</b></div>
                <div><span>Стартовый стек</span><b>${t.stackText}</b></div>
                <div><span>Участники</span><b>${t.registeredCount} / ${t.maxPlayers}</b></div>
            </div>

            <div style="display:flex; gap:14px; align-items:center; flex-wrap:wrap; margin-top:30px">
                <c:if test="${t.open}">
                    <c:choose>
                        <c:when test="${registered}">
                            <span class="badge badge-green" style="padding:10px 16px; font-size:.9rem">✓ Билет куплен</span>
                            <a class="btn btn-ghost" href="${ctx}/cabinet/tickets">Мои билеты</a>
                            <c:if test="${not t.started}">
                            <form method="post" action="${ctx}/tickets/refund" class="inline-form" data-confirm="Вернуть билет? Место за столом освободится.">
                                <input type="hidden" name="_csrf" value="${csrf}">
                                <input type="hidden" name="tournament" value="${t.id}">
                                <button class="btn btn-danger">Вернуть билет</button>
                            </form>
                            </c:if>
                        </c:when>
                        <c:when test="${t.started}">
                            <button class="btn btn-ghost btn-lg" disabled>Продажа билетов закрыта</button>
                        </c:when>
                        <c:when test="${t.full}">
                            <button class="btn btn-ghost btn-lg" disabled>Все билеты проданы</button>
                        </c:when>
                        <c:otherwise>
                            <a class="btn btn-primary btn-lg" href="${ctx}/tickets/checkout?tournament=${t.id}">
                                <svg width="18" height="18"><use href="${ic}#i-ticket"/></svg>${t.free ? 'Получить бесплатный билет' : 'Купить билет за '}${t.free ? '' : t.priceText}</a>
                            <span class="muted small">Осталось мест: <b class="green">${t.spotsLeft}</b></span>
                        </c:otherwise>
                    </c:choose>
                </c:if>
                <c:if test="${not empty t.clubAddress}">
                    <span class="muted small" style="display:inline-flex; gap:6px; align-items:center">
                        <svg width="16" height="16"><use href="${ic}#i-pin"/></svg><c:out value="${t.clubCity}"/>, <c:out value="${t.clubAddress}"/></span>
                </c:if>
            </div>
        </div>
    </div>
</section>

<section class="section-sm">
    <div class="container grid grid-side">
        <div>
            <h2 style="font-size:1.5rem">${t.finished ? 'Итоги турнира' : 'Участники с билетами'}</h2>
            <c:choose>
                <c:when test="${empty players}">
                    <div class="card empty"><svg><use href="${ic}#i-users"/></svg><p>Билеты ещё никто не купил. Будьте первым!</p></div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr>
                                <th>${t.finished ? 'Место' : '№'}</th><th>Игрок</th>
                                <c:if test="${t.finished}"><th class="num">Нокауты</th><th class="num">Очки</th></c:if>
                                <c:if test="${not t.finished}"><th class="num">Рейтинг</th></c:if>
                            </tr></thead>
                            <tbody>
                            <c:forEach var="r" items="${players}" varStatus="s">
                                <tr>
                                    <td><span class="medal-dot ${r.medal}">${t.finished ? r.place : s.index + 1}</span></td>
                                    <td><a class="player-cell" href="${ctx}/player?id=${r.userId}" style="color:inherit">
                                        <span class="avatar sm">${fn:substring(r.nickname, 0, 2)}</span>
                                        <span><b><c:out value="${r.nickname}"/></b><small><c:out value="${r.fullName}"/></small></span></a></td>
                                    <c:if test="${t.finished}">
                                        <td class="num">${r.knockouts}</td>
                                        <td class="num gold"><b>+${r.points}</b></td>
                                    </c:if>
                                    <c:if test="${not t.finished}"><td class="num">${r.rating}</td></c:if>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
        <aside class="card">
            <h3>Формат: ${t.formatLabel}</h3>
            <p class="muted small">${t.formatHint}</p>
            <hr class="divider" style="margin:20px 0">
            <h4>Очки рейтинга</h4>
            <ul class="muted small" style="padding-left:18px; margin:10px 0 0">
                <li>10 очков за каждого «пересиженного» соперника + 10 за участие</li>
                <li>Призёрам: +100 / +60 / +30</li>
                <li>Нокаут: +${t.format == 'KNOCKOUT' ? 15 : 5} очков</li>
            </ul>
            <hr class="divider" style="margin:20px 0">
            <h4>Что входит в билет</h4>
            <ul class="muted small" style="padding-left:18px; margin:10px 0 0">
                <li>Место за столом и работа дилера</li>
                <li>Стартовый стек ${t.stackText} — одинаковый у всех</li>
                <li>Очки в рейтинг RANGE по итогам турнира</li>
            </ul>
            <hr class="divider" style="margin:20px 0">
            <div class="notice gold"><svg><use href="${ic}#i-info"/></svg>
                <span>Турнир проводится без денежных призов. Победители получают кубок клуба и очки рейтинга RANGE.</span></div>
        </aside>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
