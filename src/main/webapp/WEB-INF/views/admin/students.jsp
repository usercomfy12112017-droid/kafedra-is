<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Студенти"/>
</jsp:include>
<div class="toolbar">
  <h1>Студенти</h1>
  <span class="spacer"></span>
  <a class="btn" href="${ctx}/admin/students?action=new">Додати студента</a>
</div>
<form class="toolbar card" method="get" action="${ctx}/admin/students">
  <div class="grow">
    <label for="q">Пошук (ПІБ або номер залікової)</label>
    <input type="text" id="q" name="q" maxlength="100" value="<c:out value='${q}'/>">
  </div>
  <div>
    <label for="groupId">Група</label>
    <select id="groupId" name="groupId">
      <option value="">Усі групи</option>
      <c:forEach var="g" items="${groups}">
        <option value="${g.id}" ${groupId == g.id ? 'selected' : ''}><c:out value="${g.name}"/></option>
      </c:forEach>
    </select>
  </div>
  <div>
    <label for="sort">Сортування</label>
    <select id="sort" name="sort">
      <option value="name" ${sort == 'name' ? 'selected' : ''}>За ПІБ</option>
      <option value="group" ${sort == 'group' ? 'selected' : ''}>За групою</option>
      <option value="book" ${sort == 'book' ? 'selected' : ''}>За номером залікової</option>
    </select>
  </div>
  <button type="submit" class="btn">Знайти</button>
</form>
<div class="table-wrap">
  <table>
    <thead>
      <tr><th>ПІБ</th><th>Група</th><th>Залікова</th><th>Логін</th><th>Email</th><th></th></tr>
    </thead>
    <tbody>
      <c:forEach var="s" items="${students}">
        <tr>
          <td><c:out value="${s.fullName}"/></td>
          <td><c:out value="${s.groupName}"/></td>
          <td><c:out value="${s.recordBookNo}"/></td>
          <td><c:out value="${s.login}"/></td>
          <td><c:out value="${s.email}"/></td>
          <td class="actions">
            <a class="btn small secondary" href="${ctx}/admin/students?action=edit&amp;id=${s.id}">Редагувати</a>
            <form class="inline" method="post" action="${ctx}/admin/students"
                  data-confirm="Видалити студента «${fn:escapeXml(s.fullName)}» разом з його оцінками?">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="${s.id}">
              <button type="submit" class="btn small danger">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty students}"><div class="empty">Студентів не знайдено.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
