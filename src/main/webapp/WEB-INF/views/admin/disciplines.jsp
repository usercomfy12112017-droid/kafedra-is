<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Дисципліни"/>
</jsp:include>
<div class="toolbar">
  <h1>Навчальні дисципліни</h1>
  <span class="spacer"></span>
  <a class="btn" href="${ctx}/admin/disciplines?action=new">Додати дисципліну</a>
</div>
<div class="table-wrap">
  <table>
    <thead>
      <tr><th>Назва</th><th class="num">Кредити</th><th class="num">Години</th><th>Контроль</th><th class="num">Семестр</th><th></th></tr>
    </thead>
    <tbody>
      <c:forEach var="d" items="${disciplines}">
        <tr>
          <td><c:out value="${d.name}"/></td>
          <td class="num"><c:out value="${d.credits}"/></td>
          <td class="num"><c:out value="${d.totalHours}"/></td>
          <td><c:out value="${d.controlType.title}"/></td>
          <td class="num"><c:out value="${d.semester}"/></td>
          <td class="actions">
            <a class="btn small secondary" href="${ctx}/admin/disciplines?action=edit&amp;id=${d.id}">Редагувати</a>
            <form class="inline" method="post" action="${ctx}/admin/disciplines"
                  data-confirm="Видалити дисципліну «${fn:escapeXml(d.name)}» разом з оцінками?">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="${d.id}">
              <button type="submit" class="btn small danger">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty disciplines}"><div class="empty">Дисциплін ще немає.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
