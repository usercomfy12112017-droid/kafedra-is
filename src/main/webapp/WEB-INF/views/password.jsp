<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Зміна пароля"/>
</jsp:include>
<h1>Зміна пароля</h1>
<div class="card">
  <form method="post" action="${ctx}/profile/password" novalidate>
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <div class="form-grid">
      <div class="full">
        <label for="oldPassword">Поточний пароль</label>
        <input type="password" id="oldPassword" name="oldPassword" autocomplete="current-password">
        <c:if test="${not empty errors.oldPassword}"><div class="field-error"><c:out value="${errors.oldPassword}"/></div></c:if>
      </div>
      <div>
        <label for="newPassword">Новий пароль</label>
        <input type="password" id="newPassword" name="newPassword" autocomplete="new-password">
        <div class="hint">8–72 символи, щонайменше одна літера та одна цифра</div>
        <c:if test="${not empty errors.newPassword}"><div class="field-error"><c:out value="${errors.newPassword}"/></div></c:if>
      </div>
      <div>
        <label for="repeat">Повторіть новий пароль</label>
        <input type="password" id="repeat" name="repeat" autocomplete="new-password">
        <c:if test="${not empty errors.repeat}"><div class="field-error"><c:out value="${errors.repeat}"/></div></c:if>
      </div>
    </div>
    <div class="form-actions">
      <button type="submit" class="btn">Змінити пароль</button>
      <a class="btn secondary" href="${ctx}/home">Скасувати</a>
    </div>
  </form>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
