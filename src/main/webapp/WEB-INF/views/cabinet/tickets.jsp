<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-sm">
    <div class="container">
        <%@ include file="/WEB-INF/views/partials/cabinet-head.jspf" %>

        <div class="card-title"><h3>Действующие билеты</h3><a class="btn btn-outline btn-sm" href="${ctx}/tournaments">Купить билет</a></div>
        <c:choose>
            <c:when test="${ticketCount == 0}">
                <div class="card empty"><svg><use href="${ic}#i-ticket"/></svg><p>Билетов на предстоящие турниры пока нет.</p>
                    <a class="btn btn-primary btn-sm" href="${ctx}/tournaments">Выбрать турнир</a></div>
            </c:when>
            <c:otherwise>
                <div class="ticket-list">
                    <c:forEach var="tk" items="${tickets}">
                        <c:if test="${tk.active}">
                            <div>
                                <%@ include file="/WEB-INF/views/partials/ticket-card.jspf" %>
                                <c:if test="${tk.refundable}">
                                    <form method="post" action="${ctx}/tickets/refund" class="ticket-action" data-confirm="Вернуть билет? Место за столом освободится.">
                                        <input type="hidden" name="_csrf" value="${csrf}">
                                        <input type="hidden" name="tournament" value="${tk.tournamentId}">
                                        <input type="hidden" name="back" value="/cabinet/tickets">
                                        <button class="btn btn-danger btn-sm">Вернуть билет</button>
                                    </form>
                                </c:if>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>

        <div class="card mt-3">
            <div class="card-title"><h3>История покупок</h3><span class="muted small">всего: ${fn:length(tickets)}</span></div>
            <c:choose>
                <c:when test="${empty tickets}"><div class="empty"><p>Вы ещё не покупали билеты</p></div></c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Билет</th><th>Турнир</th><th>Оплата</th><th>Статус</th><th class="num">Сумма</th></tr></thead>
                            <tbody>
                            <c:forEach var="tk" items="${tickets}">
                                <tr>
                                    <td><b class="mono small">${tk.number}</b><br><span class="muted tiny">${tk.createdText}</span></td>
                                    <td><a href="${ctx}/tournaments/view?id=${tk.tournamentId}"><c:out value="${tk.tournamentTitle}"/></a><br><span class="muted tiny">${tk.startText}</span></td>
                                    <td class="small">${tk.paymentLabel}</td>
                                    <td><span class="badge ${tk.active ? 'badge-green' : (tk.refunded ? 'badge-red' : '')} badge-dot">${tk.statusLabel}</span></td>
                                    <td class="num">${tk.amountText}</td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>
