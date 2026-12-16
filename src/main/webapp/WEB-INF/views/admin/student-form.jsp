<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isNew" value="${empty student.id}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Студент"/>
</jsp:include>
<h1><c:out value="${isNew ? 'Новий студент' : 'Редагування студента'}"/></h1>
<div class="card">
  <form method="post" action="${ctx}/admin/students" novalidate>
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${student.id}">
    <div class="form-grid">
      <div class="full">
        <label for="fullName">ПІБ</label>
        <input type="text" id="fullName" name="fullName" maxlength="120" value="<c:out value='${student.fullName}'/>">
        <c:if test="${not empty errors.fullName}"><div class="field-error"><c:out value="${errors.fullName}"/></div></c:if>
      </div>
      <div>
        <label for="groupId">Група</label>
        <select id="groupId" name="groupId">
          <option value="">— оберіть групу —</option>
          <c:forEach var="g" items="${groups}">
            <option value="${g.id}" ${student.groupId == g.id ? 'selected' : ''}><c:out value="${g.name}"/></option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.groupId}"><div class="field-error"><c:out value="${errors.groupId}"/></div></c:if>
      </div>
      <div>
        <label for="recordBookNo">Номер залікової книжки</label>
        <input type="text" id="recordBookNo" name="recordBookNo" maxlength="20" value="<c:out value='${student.recordBookNo}'/>">
        <c:if test="${not empty errors.recordBookNo}"><div class="field-error"><c:out value="${errors.recordBookNo}"/></div></c:if>
      </div>
      <div class="full">
        <label for="email">Email (необов’язково)</label>
        <input type="text" id="email" name="email" maxlength="120" value="<c:out value='${student.email}'/>">
        <c:if test="${not empty errors.email}"><div class="field-error"><c:out value="${errors.email}"/></div></c:if>
      </div>
      <div>
        <label for="login">Логін</label>
        <input type="text" id="login" name="login" maxlength="50" value="<c:out value='${login}'/>" ${isNew ? '' : 'readonly'}>
        <c:if test="${not empty errors.login}"><div class="field-error"><c:out value="${errors.login}"/></div></c:if>
      </div>
      <c:if test="${isNew}">
        <div>
          <label for="password">Початковий пароль</label>
          <input type="password" id="password" name="password" autocomplete="new-password">
          <div class="hint">8–72 символи, літера і цифра</div>
          <c:if test="${not empty errors.password}"><div class="field-error"><c:out value="${errors.password}"/></div></c:if>
        </div>
      </c:if>
    </div>
    <div class="form-actions">
      <button type="submit" class="btn">Зберегти</button>
      <a class="btn secondary" href="${ctx}/admin/students">Скасувати</a>
    </div>
  </form>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
