<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Помилка"/>
</jsp:include>
<div class="card">
  <h1>
    <c:choose>
      <c:when test="${code == 403}">Доступ заборонено (403)</c:when>
      <c:when test="${code == 404}">Сторінку не знайдено (404)</c:when>
      <c:otherwise>Внутрішня помилка сервера</c:otherwise>
    </c:choose>
  </h1>
  <p>
    <c:choose>
      <c:when test="${code == 403}">У вашої ролі немає прав на цю дію або сторінку.</c:when>
      <c:when test="${code == 404}">Запитаний запис або адреса не існує.</c:when>
      <c:otherwise>Спробуйте повторити дію пізніше. Деталі записано в журнал сервера.</c:otherwise>
    </c:choose>
  </p>
  <a class="btn" href="${ctx}/home">На головну</a>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
