<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <div class="admin-bar">
            <div><div class="eyebrow">Администрирование</div><h1>Панель управления клубом</h1></div>
            <a class="btn btn-primary" href="${ctx}/admin/tournaments#new">+ Новый турнир</a>
        </div>
        <%@ include file="/WEB-INF/views/partials/admin-tabs.jspf" %>

        <div class="stats">
            <div class="stat accent"><span>Выручка <svg><use href="${ic}#i-wallet"/></svg></span><b>${revenue}</b><small>продано билетов: ${ticketsCount}</small></div>
            <div class="stat"><span>Игроки <svg><use href="${ic}#i-users"/></svg></span><b>${playersCount}</b><small>в рейтинге клуба</small></div>
            <div class="stat"><span>Открытые турниры <svg><use href="${ic}#i-calendar"/></svg></span><b>${openCount}</b><small>${finishedCount} завершено</small></div>
            <div class="stat"><span>Новые заявки <svg><use href="${ic}#i-inbox"/></svg></span><b>${newRequests + unreadFeedback}</b><small>франшиза: ${newRequests} · сообщения: ${unreadFeedback}</small></div>
        </div>

        <div class="grid grid-2" style="align-items:start">
            <div class="card">
                <div class="card-title"><h3>Последние продажи</h3></div>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>Билет</th><th>Игрок</th><th>Турнир</th><th class="num">Сумма</th></tr></thead>
                        <tbody>
                        <c:forEach var="k" items="${tickets}">
                            <tr>
                                <td><b class="mono small">${k.number}</b><br><span class="muted tiny">${k.createdText}</span></td>
                                <td><c:out value="${k.userNickname}"/></td>
                                <td><c:out value="${k.tournamentTitle}"/><c:if test="${k.refunded}"><br><span class="red tiny">возврат</span></c:if></td>
                                <td class="num">${k.amountText}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
            <div class="card">
                <div class="card-title"><h3>Ближайшие турниры</h3><a class="small" href="${ctx}/admin/tournaments">Все →</a></div>
                <div class="mini-list">
                    <c:forEach var="t" items="${upcoming}">
                        <a class="mini-item" href="${ctx}/admin/tournament?id=${t.id}">
                            <div class="t-date"><b>${t.day}</b><span>${t.month}</span></div>
                            <div><b><c:out value="${t.title}"/></b><small>${t.time} · ${t.formatLabel} · ${t.priceText}</small></div>
                            <span class="badge ${t.fillPercent >= 70 ? 'badge-gold' : 'badge-green'}">${t.registeredCount}/${t.maxPlayers}</span>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
