<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <div class="admin-bar">
            <div>
                <a class="muted small" href="${ctx}/admin/tournaments">← Все турниры</a>
                <h1 class="mt-1"><c:out value="${t.title}"/></h1>
                <span class="muted">${t.startText} · ${t.formatLabel} · билет: ${t.priceText} · выручка: ${revenue} · <span class="badge ${t.open ? 'badge-green' : ''} badge-dot">${t.statusLabel}</span></span>
            </div>
            <a class="btn btn-ghost" href="${ctx}/tournaments/view?id=${t.id}" target="_blank">Страница турнира ↗</a>
        </div>
        <%@ include file="/WEB-INF/views/partials/admin-tabs.jspf" %>

        <div class="grid grid-side">
            <div>
                <c:choose>
                    <c:when test="${t.open && fn:length(players) >= 2}">
                        <form class="card" method="post" action="${ctx}/admin/tournament/finish"
                              data-confirm="Подвести итоги? Очки рейтинга будут начислены, изменить результаты будет нельзя.">
                            <input type="hidden" name="_csrf" value="${csrf}">
                            <input type="hidden" name="id" value="${t.id}">
                            <div class="card-title">
                                <h3>Ввод результатов</h3>
                                <button type="button" class="btn btn-ghost btn-sm" data-autofill>Заполнить по порядку</button>
                            </div>
                            <p class="muted small">Укажите итоговое место каждого игрока (1 — победитель) и количество выбитых им соперников.
                                Очки рассчитываются автоматически по формуле рейтинга RANGE.</p>
                            <div class="table-wrap">
                                <table class="table">
                                    <thead><tr><th>Игрок</th><th class="num">Рейтинг</th><th>Место</th><th>Нокауты</th></tr></thead>
                                    <tbody>
                                    <c:forEach var="r" items="${players}">
                                        <tr>
                                            <td><b><c:out value="${r.nickname}"/></b><br><span class="muted tiny"><c:out value="${r.fullName}"/></span></td>
                                            <td class="num muted">${r.rating}</td>
                                            <td><input class="input" type="number" name="place_${r.id}" min="1" max="${fn:length(players)}" required data-place></td>
                                            <td><input class="input" type="number" name="ko_${r.id}" min="0" value="0"></td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            <button class="btn btn-green mt-3">Подвести итоги и начислить рейтинг</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <div class="card">
                            <div class="card-title"><h3>${t.finished ? 'Итоги' : 'Участники'}</h3><span class="muted small">${fn:length(players)} игроков</span></div>
                            <c:if test="${t.open}"><p class="muted small">Для подведения итогов нужно минимум 2 участника.</p></c:if>
                            <div class="table-wrap">
                                <table class="table">
                                    <thead><tr><th>Место</th><th>Игрок</th><th class="num">Нокауты</th><th class="num">Очки</th></tr></thead>
                                    <tbody>
                                    <c:forEach var="r" items="${players}" varStatus="s">
                                        <tr>
                                            <td><span class="medal-dot ${r.medal}">${empty r.place ? '—' : r.place}</span></td>
                                            <td><b><c:out value="${r.nickname}"/></b></td>
                                            <td class="num">${r.knockouts}</td>
                                            <td class="num gold">${r.points > 0 ? '+' : ''}${r.points}</td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div style="display:grid; gap:20px">
                <c:if test="${t.open}">
                    <form class="card form" method="post" action="${ctx}/admin/tournament/update">
                        <input type="hidden" name="_csrf" value="${csrf}">
                        <input type="hidden" name="id" value="${t.id}">
                        <h3>Параметры турнира</h3>
                        <c:set var="ft" value="${t}"/>
                        <%@ include file="/WEB-INF/views/partials/tournament-form.jspf" %>
                        <button class="btn btn-primary btn-block">Сохранить</button>
                    </form>
                    <form class="card" method="post" action="${ctx}/admin/tournament/cancel"
                          data-confirm="Отменить турнир? Стоимость билетов вернётся всем участникам.">
                        <input type="hidden" name="_csrf" value="${csrf}">
                        <input type="hidden" name="id" value="${t.id}">
                        <h3>Отмена турнира</h3>
                        <p class="muted small">Продано билетов: ${t.registeredCount} на сумму ${revenue}. Стоимость вернётся всем участникам.</p>
                        <button class="btn btn-danger btn-block">Отменить турнир</button>
                    </form>
                </c:if>
                <c:if test="${not t.open}">
                    <div class="card"><h3>Турнир закрыт</h3><p class="muted small mb-0">Редактирование недоступно: турнир ${t.finished ? 'завершён' : 'отменён'}.</p></div>
                </c:if>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
