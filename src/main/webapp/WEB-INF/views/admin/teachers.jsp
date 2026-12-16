<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Викладачі"/>
</jsp:include>
<div class="toolbar">
  <h1>Викладачі кафедри</h1>
  <span class="spacer"></span>
  <a class="btn" href="${ctx}/admin/teachers?action=new">Додати викладача</a>
</div>
<div class="table-wrap">
  <table>
    <thead>
      <tr><th>ПІБ</th><th>Посада</th><th>Науковий ступінь</th><th>Логін</th><th>Email</th><th></th></tr>
    </thead>
    <tbody>
      <c:forEach var="t" items="${teachers}">
        <tr>
          <td><c:out value="${t.fullName}"/></td>
          <td><c:out value="${t.position}"/></td>
          <td><c:out value="${t.degree}"/></td>
          <td><c:out value="${t.login}"/></td>
          <td><c:out value="${t.email}"/></td>
          <td class="actions">
            <a class="btn small secondary" href="${ctx}/admin/teachers?action=edit&amp;id=${t.id}">Редагувати</a>
            <form class="inline" method="post" action="${ctx}/admin/teachers"
                  data-confirm="Видалити викладача «${fn:escapeXml(t.fullName)}»?">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="${t.id}">
              <button type="submit" class="btn small danger">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty teachers}"><div class="empty">Викладачів ще немає.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
