<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="aid" value="${book.assignment.id}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Оцінки"/>
</jsp:include>
<div class="toolbar">
  <h1>Оцінки: <c:out value="${book.discipline.name}"/></h1>
  <span class="spacer"></span>
  <a class="btn secondary" href="${ctx}/teacher/grades">До списку дисциплін</a>
</div>
<div class="card">
  <strong>Група:</strong> <c:out value="${book.group.name}"/> ·
  <strong>Контроль:</strong> <c:out value="${book.discipline.controlType.title}"/> ·
  <strong>Кредити:</strong> <c:out value="${book.discipline.credits}"/>
  <div class="hint">Оцінка — ціле число від 0 до 100. Для зарахування потрібно щонайменше 60 балів.</div>
</div>
<div class="table-wrap">
  <table>
    <thead>
      <tr><th>ПІБ</th><th>Залікова</th><th>Оцінка і примітка</th><th>ECTS</th><th>Дата</th><th></th></tr>
    </thead>
    <tbody>
      <c:forEach var="r" items="${book.rows}">
        <tr>
          <td><c:out value="${r.studentName}"/></td>
          <td><c:out value="${r.recordBookNo}"/></td>
          <td>
            <form class="grade-form" method="post" action="${ctx}/teacher/grades">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="assignmentId" value="${aid}">
              <input type="hidden" name="studentId" value="${r.studentId}">
              <input type="number" name="score" min="0" max="100" required aria-label="Оцінка"
                     value="${r.graded ? r.score : ''}">
              <input type="text" name="note" maxlength="255" placeholder="Примітка" aria-label="Примітка"
                     value="<c:out value='${r.note}'/>">
              <button type="submit" class="btn small">Зберегти</button>
            </form>
          </td>
          <td>
            <c:choose>
              <c:when test="${r.graded}"><span class="badge ${r.passed ? '' : 'fail'}"><c:out value="${r.ects}"/></span></c:when>
              <c:otherwise><span class="badge none">—</span></c:otherwise>
            </c:choose>
          </td>
          <td><fmt:formatDate value="${r.gradeDateUtil}" pattern="dd.MM.yyyy"/></td>
          <td class="actions">
            <c:if test="${r.graded}">
              <form class="inline" method="post" action="${ctx}/teacher/grades" data-confirm="Видалити оцінку?">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="assignmentId" value="${aid}">
                <input type="hidden" name="studentId" value="${r.studentId}">
                <button type="submit" class="btn small danger">Видалити</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty book.rows}"><div class="empty">У групі немає студентів.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
