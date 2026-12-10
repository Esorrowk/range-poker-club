<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <%@ include file="/WEB-INF/views/partials/cabinet-head.jspf" %>

        <div class="grid grid-2" style="align-items:start">
            <div class="card">
                <div class="card-title"><h3>Движение фишек</h3><span class="muted small">последние 50 операций</span></div>
                <c:choose>
                    <c:when test="${empty transactions}"><div class="empty"><p>Операций пока нет</p></div></c:when>
                    <c:otherwise>
                        <div class="table-wrap">
                            <table class="table">
                                <thead><tr><th>Дата</th><th>Операция</th><th class="num">Фишки</th></tr></thead>
                                <tbody>
                                <c:forEach var="tx" items="${transactions}">
                                    <tr>
                                        <td class="muted small nowrap">${tx.createdText}</td>
                                        <td><b class="small">${tx.typeLabel}</b><br><span class="muted tiny"><c:out value="${tx.description}"/></span></td>
                                        <td class="num"><b class="${tx.positive ? 'green' : 'red'}">${tx.amountText}</b></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="card">
                <div class="card-title"><h3>Мои заказы</h3><a class="btn btn-outline btn-sm" href="${ctx}/chips">Купить фишки</a></div>
                <c:choose>
                    <c:when test="${empty orders}">
                        <div class="empty"><svg><use href="${ic}#i-wallet"/></svg><p>Вы ещё не покупали фишки</p></div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-wrap">
                            <table class="table">
                                <thead><tr><th>Заказ</th><th>Пакет</th><th class="num">Фишки</th><th class="num">Сумма</th></tr></thead>
                                <tbody>
                                <c:forEach var="o" items="${orders}">
                                    <tr>
                                        <td><b class="mono small">${o.number}</b><br><span class="muted tiny">${o.createdText} · ${o.paymentLabel}</span></td>
                                        <td><c:out value="${o.packageName}"/></td>
                                        <td class="num gold">+${o.chipsText}</td>
                                        <td class="num">${o.amountText}</td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
