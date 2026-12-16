<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Група"/>
</jsp:include>
<h1><c:out value="${empty group.id ? 'Нова група' : 'Редагування групи'}"/></h1>
<div class="card">
  <form method="post" action="${ctx}/admin/groups" novalidate>
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${group.id}">
    <div class="form-grid">
      <div>
        <label for="name">Назва групи</label>
        <input type="text" id="name" name="name" maxlength="20" value="<c:out value='${group.name}'/>">
        <c:if test="${not empty errors.name}"><div class="field-error"><c:out value="${errors.name}"/></div></c:if>
      </div>
      <div>
        <label for="course">Курс (1–6)</label>
        <input type="number" id="course" name="course" min="1" max="6" value="${group.course == 0 ? '' : group.course}">
        <c:if test="${not empty errors.course}"><div class="field-error"><c:out value="${errors.course}"/></div></c:if>
      </div>
      <div class="full">
        <label for="specialty">Спеціальність</label>
        <input type="text" id="specialty" name="specialty" maxlength="100" value="<c:out value='${group.specialty}'/>">
        <c:if test="${not empty errors.specialty}"><div class="field-error"><c:out value="${errors.specialty}"/></div></c:if>
      </div>
    </div>
    <div class="form-actions">
      <button type="submit" class="btn">Зберегти</button>
      <a class="btn secondary" href="${ctx}/admin/groups">Скасувати</a>
    </div>
  </form>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
