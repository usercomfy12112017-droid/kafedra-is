<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Вхід"/>
</jsp:include>
<div class="card login-box">
  <h1>Вхід до системи</h1>
  <c:if test="${not empty error}">
    <div class="alert err" role="alert"><c:out value="${error}"/></div>
  </c:if>
  <form method="post" action="${ctx}/login" novalidate>
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <div class="field">
      <label for="login">Логін</label>
      <input type="text" id="login" name="login" value="<c:out value='${login}'/>" autocomplete="username" autofocus>
      <c:if test="${not empty errors.login}"><div class="field-error"><c:out value="${errors.login}"/></div></c:if>
    </div>
    <div class="field">
      <label for="password">Пароль</label>
      <input type="password" id="password" name="password" autocomplete="current-password">
      <c:if test="${not empty errors.password}"><div class="field-error"><c:out value="${errors.password}"/></div></c:if>
    </div>
    <button type="submit" class="btn">Увійти</button>
  </form>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
