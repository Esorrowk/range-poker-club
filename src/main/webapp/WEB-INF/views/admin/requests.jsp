<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <div class="admin-bar"><div><div class="eyebrow">Администрирование</div><h1>Заявки и сообщения</h1></div></div>
        <%@ include file="/WEB-INF/views/partials/admin-tabs.jspf" %>

        <h2 style="font-size:1.4rem">Заявки на франшизу</h2>
        <div class="table-wrap">
            <table class="table">
                <thead><tr><th>Дата</th><th>Контакт</th><th>Город / формат</th><th>Комментарий</th><th>Статус</th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${requests}">
                    <tr>
                        <td class="muted small nowrap">${f.createdText}</td>
                        <td><b><c:out value="${f.name}"/></b><br><span class="small"><c:out value="${f.phone}"/></span><br><span class="muted small"><c:out value="${f.email}"/></span></td>
                        <td><c:out value="${f.city}"/><br><span class="badge badge-gold"><c:out value="${f.packageName}"/></span></td>
                        <td class="small muted" style="max-width:320px"><c:out value="${f.message}"/></td>
                        <td>
                            <form class="inline-form" method="post" action="${ctx}/admin/requests/status">
                                <input type="hidden" name="_csrf" value="${csrf}">
                                <input type="hidden" name="id" value="${f.id}">
                                <select class="input" name="status" data-autosubmit>
                                    <option value="NEW" ${f.status == 'NEW' ? 'selected' : ''}>Новая</option>
                                    <option value="IN_WORK" ${f.status == 'IN_WORK' ? 'selected' : ''}>В работе</option>
                                    <option value="DONE" ${f.status == 'DONE' ? 'selected' : ''}>Обработана</option>
                                </select>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <c:if test="${empty requests}"><div class="card empty mt-2"><p>Заявок пока нет</p></div></c:if>

        <h2 style="font-size:1.4rem; margin-top:40px" id="messages">Сообщения с сайта</h2>
        <div class="grid grid-2">
            <c:forEach var="m" items="${messages}">
                <div class="card" style="${m.read ? 'opacity:.6' : 'border-color:rgba(230,188,99,.35)'}">
                    <div class="card-title" style="margin-bottom:10px">
                        <span class="badge ${m.read ? '' : 'badge-gold'}"><c:out value="${m.topic}"/></span>
                        <span class="muted tiny">${m.createdText}</span>
                    </div>
                    <b><c:out value="${m.name}"/></b> · <a class="small" href="mailto:${fn:escapeXml(m.email)}"><c:out value="${m.email}"/></a>
                    <p class="muted mt-1" style="white-space:pre-line"><c:out value="${m.message}"/></p>
                    <c:if test="${not m.read}">
                        <form method="post" action="${ctx}/admin/feedback/read">
                            <input type="hidden" name="_csrf" value="${csrf}">
                            <input type="hidden" name="id" value="${m.id}">
                            <button class="btn btn-ghost btn-sm">Отметить прочитанным</button>
                        </form>
                    </c:if>
                </div>
            </c:forEach>
        </div>
        <c:if test="${empty messages}"><div class="card empty"><p>Сообщений нет</p></div></c:if>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
