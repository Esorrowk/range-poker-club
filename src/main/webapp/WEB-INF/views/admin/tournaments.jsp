<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <div class="admin-bar"><div><div class="eyebrow">Администрирование</div><h1>Турниры</h1></div></div>
        <%@ include file="/WEB-INF/views/partials/admin-tabs.jspf" %>

        <div class="grid grid-side">
            <div class="table-wrap">
                <table class="table">
                    <thead><tr><th>Дата</th><th>Турнир</th><th>Статус</th><th class="num">Игроки</th><th class="num">Билет</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="t" items="${tournaments}">
                        <tr>
                            <td class="nowrap muted small">${t.startDate}<br>${t.time}</td>
                            <td><b><c:out value="${t.title}"/></b><br><span class="muted tiny">${t.formatLabel}</span></td>
                            <td><span class="badge ${t.open ? 'badge-green' : (t.finished ? '' : 'badge-red')} badge-dot">${t.statusLabel}</span></td>
                            <td class="num">${t.registeredCount}/${t.maxPlayers}</td>
                            <td class="num">${t.priceText}</td>
                            <td class="num"><a class="btn btn-ghost btn-sm" href="${ctx}/admin/tournament?id=${t.id}">${t.open ? 'Управлять' : 'Открыть'}</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <form class="card form summary" method="post" action="${ctx}/admin/tournaments/create" id="new">
                <input type="hidden" name="_csrf" value="${csrf}">
                <h3>Новый турнир</h3>
                <c:set var="ft" value="${null}"/>
                <%@ include file="/WEB-INF/views/partials/tournament-form.jspf" %>
                <button class="btn btn-primary btn-block">Создать турнир</button>
            </form>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
