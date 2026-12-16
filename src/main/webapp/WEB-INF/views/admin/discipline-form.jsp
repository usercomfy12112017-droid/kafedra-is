<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Дисципліна"/>
</jsp:include>
<h1><c:out value="${empty discipline.id ? 'Нова дисципліна' : 'Редагування дисципліни'}"/></h1>
<div class="card">
  <form method="post" action="${ctx}/admin/disciplines" novalidate>
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${discipline.id}">
    <div class="form-grid">
      <div class="full">
        <label for="name">Назва дисципліни</label>
        <input type="text" id="name" name="name" maxlength="150" value="<c:out value='${discipline.name}'/>">
        <c:if test="${not empty errors.name}"><div class="field-error"><c:out value="${errors.name}"/></div></c:if>
      </div>
      <div>
        <label for="credits">Кредити ECTS</label>
        <input type="number" id="credits" name="credits" min="1" max="30" value="${discipline.credits == 0 ? '' : discipline.credits}">
        <c:if test="${not empty errors.credits}"><div class="field-error"><c:out value="${errors.credits}"/></div></c:if>
      </div>
      <div>
        <label for="totalHours">Кількість годин</label>
        <input type="number" id="totalHours" name="totalHours" min="1" max="900" value="${discipline.totalHours == 0 ? '' : discipline.totalHours}">
        <c:if test="${not empty errors.totalHours}"><div class="field-error"><c:out value="${errors.totalHours}"/></div></c:if>
      </div>
      <div>
        <label for="controlType">Форма контролю</label>
        <select id="controlType" name="controlType">
          <option value="">— оберіть —</option>
          <c:forEach var="t" items="${controlTypes}">
            <option value="${t.name()}" ${discipline.controlType == t ? 'selected' : ''}><c:out value="${t.title}"/></option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.controlType}"><div class="field-error"><c:out value="${errors.controlType}"/></div></c:if>
      </div>
      <div>
        <label for="semester">Семестр (1–12)</label>
        <input type="number" id="semester" name="semester" min="1" max="12" value="${discipline.semester == 0 ? '' : discipline.semester}">
        <c:if test="${not empty errors.semester}"><div class="field-error"><c:out value="${errors.semester}"/></div></c:if>
      </div>
    </div>
    <div class="form-actions">
      <button type="submit" class="btn">Зберегти</button>
      <a class="btn secondary" href="${ctx}/admin/disciplines">Скасувати</a>
    </div>
  </form>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
