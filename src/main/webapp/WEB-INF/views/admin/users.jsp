<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <div class="admin-bar">
            <div><div class="eyebrow">Администрирование</div><h1>Игроки</h1></div>
            <form class="search" method="get" action="${ctx}/admin/users">
                <input class="input" name="q" value="${fn:escapeXml(q)}" placeholder="Никнейм, имя или e-mail">
                <button class="btn btn-ghost">Найти</button>
            </form>
        </div>
        <%@ include file="/WEB-INF/views/partials/admin-tabs.jspf" %>

        <div class="table-wrap">
            <table class="table">
                <thead><tr><th>Игрок</th><th>Контакты</th><th class="num">Рейтинг</th><th class="num">Фишки</th><th>Начислить / списать</th><th>Роль</th></tr></thead>
                <tbody>
                <c:forEach var="u" items="${users}">
                    <tr>
                        <td><a class="player-cell" href="${ctx}/player?id=${u.id}" style="color:inherit">
                            <span class="avatar sm ${u.admin ? '' : 'alt'}">${u.initials}</span>
                            <span><b><c:out value="${u.nickname}"/></b><small><c:out value="${u.fullName}"/></small></span></a></td>
                        <td class="small"><c:out value="${u.email}"/><br><span class="muted"><c:out value="${u.phone}"/></span></td>
                        <td class="num">${u.rating}</td>
                        <td class="num gold"><b>${u.balanceText}</b></td>
                        <td>
                            <form class="inline-form" method="post" action="${ctx}/admin/users/chips">
                                <input type="hidden" name="_csrf" value="${csrf}">
                                <input type="hidden" name="id" value="${u.id}">
                                <input type="hidden" name="q" value="${fn:escapeXml(q)}">
                                <input class="input" type="number" name="delta" placeholder="±" style="width:90px" required>
                                <input class="input" name="comment" placeholder="Комментарий" style="width:140px">
                                <button class="btn btn-ghost btn-sm">OK</button>
                            </form>
                        </td>
                        <td>
                            <form class="inline-form" method="post" action="${ctx}/admin/users/role">
                                <input type="hidden" name="_csrf" value="${csrf}">
                                <input type="hidden" name="id" value="${u.id}">
                                <select class="input" name="role" data-autosubmit ${u.id == me.id ? 'disabled' : ''}>
                                    <option value="PLAYER" ${u.admin ? '' : 'selected'}>Игрок</option>
                                    <option value="ADMIN" ${u.admin ? 'selected' : ''}>Админ</option>
                                </select>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <c:if test="${empty users}"><div class="card empty mt-2"><p>Ничего не найдено</p></div></c:if>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
