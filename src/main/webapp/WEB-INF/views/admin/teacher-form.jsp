<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isNew" value="${empty teacher.id}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Викладач"/>
</jsp:include>
<h1><c:out value="${isNew ? 'Новий викладач' : 'Редагування викладача'}"/></h1>
<div class="card">
  <form method="post" action="${ctx}/admin/teachers" novalidate>
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${teacher.id}">
    <div class="form-grid">
      <div class="full">
        <label for="fullName">ПІБ</label>
        <input type="text" id="fullName" name="fullName" maxlength="120" value="<c:out value='${teacher.fullName}'/>">
        <c:if test="${not empty errors.fullName}"><div class="field-error"><c:out value="${errors.fullName}"/></div></c:if>
      </div>
      <div>
        <label for="position">Посада</label>
        <input type="text" id="position" name="position" maxlength="60" value="<c:out value='${teacher.position}'/>">
        <c:if test="${not empty errors.position}"><div class="field-error"><c:out value="${errors.position}"/></div></c:if>
      </div>
      <div>
        <label for="degree">Науковий ступінь (необов’язково)</label>
        <input type="text" id="degree" name="degree" maxlength="60" value="<c:out value='${teacher.degree}'/>">
        <c:if test="${not empty errors.degree}"><div class="field-error"><c:out value="${errors.degree}"/></div></c:if>
      </div>
      <div class="full">
        <label for="email">Email (необов’язково)</label>
        <input type="text" id="email" name="email" maxlength="120" value="<c:out value='${teacher.email}'/>">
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
      <a class="btn secondary" href="${ctx}/admin/teachers">Скасувати</a>
    </div>
  </form>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
