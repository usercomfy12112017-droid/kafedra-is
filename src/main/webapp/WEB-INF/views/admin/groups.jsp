<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Групи"/>
</jsp:include>
<div class="toolbar">
  <h1>Навчальні групи</h1>
  <span class="spacer"></span>
  <a class="btn" href="${ctx}/admin/groups?action=new">Додати групу</a>
</div>
<div class="table-wrap">
  <table>
    <thead>
      <tr><th>Назва</th><th class="num">Курс</th><th>Спеціальність</th><th></th></tr>
    </thead>
    <tbody>
      <c:forEach var="g" items="${groups}">
        <tr>
          <td><c:out value="${g.name}"/></td>
          <td class="num"><c:out value="${g.course}"/></td>
          <td><c:out value="${g.specialty}"/></td>
          <td class="actions">
            <a class="btn small secondary" href="${ctx}/admin/groups?action=edit&amp;id=${g.id}">Редагувати</a>
            <form class="inline" method="post" action="${ctx}/admin/groups"
                  data-confirm="Видалити групу «${fn:escapeXml(g.name)}»?">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="${g.id}">
              <button type="submit" class="btn small danger">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty groups}"><div class="empty">Груп ще немає.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
