<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Закріплення"/>
</jsp:include>
<h1>Закріплення викладачів за дисциплінами</h1>
<form class="toolbar card" method="post" action="${ctx}/admin/assignments">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <input type="hidden" name="action" value="create">
  <div class="grow">
    <label for="teacherId">Викладач</label>
    <select id="teacherId" name="teacherId" required>
      <option value="">— оберіть —</option>
      <c:forEach var="t" items="${teachers}"><option value="${t.id}"><c:out value="${t.fullName}"/></option></c:forEach>
    </select>
  </div>
  <div class="grow">
    <label for="disciplineId">Дисципліна</label>
    <select id="disciplineId" name="disciplineId" required>
      <option value="">— оберіть —</option>
      <c:forEach var="d" items="${disciplines}"><option value="${d.id}"><c:out value="${d.name}"/></option></c:forEach>
    </select>
  </div>
  <div>
    <label for="groupId">Група</label>
    <select id="groupId" name="groupId" required>
      <option value="">— оберіть —</option>
      <c:forEach var="g" items="${groups}"><option value="${g.id}"><c:out value="${g.name}"/></option></c:forEach>
    </select>
  </div>
  <button type="submit" class="btn">Закріпити</button>
</form>
<div class="table-wrap">
  <table>
    <thead><tr><th>Група</th><th>Дисципліна</th><th>Викладач</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="a" items="${assignments}">
        <tr>
          <td><c:out value="${a.groupName}"/></td>
          <td><c:out value="${a.disciplineName}"/></td>
          <td><c:out value="${a.teacherName}"/></td>
          <td class="actions">
            <form class="inline" method="post" action="${ctx}/admin/assignments" data-confirm="Скасувати закріплення?">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="${a.id}">
              <button type="submit" class="btn small danger">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty assignments}"><div class="empty">Закріплень ще немає.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
