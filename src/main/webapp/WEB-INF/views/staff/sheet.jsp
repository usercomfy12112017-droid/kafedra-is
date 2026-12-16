<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Відомість"/>
</jsp:include>
<h1>Відомість групи з дисципліни</h1>
<form class="toolbar card" method="get" action="${ctx}/staff/sheet">
  <div>
    <label for="groupId">Група</label>
    <select id="groupId" name="groupId" required>
      <option value="">— оберіть —</option>
      <c:forEach var="g" items="${groups}">
        <option value="${g.id}" ${groupId == g.id ? 'selected' : ''}><c:out value="${g.name}"/></option>
      </c:forEach>
    </select>
  </div>
  <div class="grow">
    <label for="disciplineId">Дисципліна</label>
    <select id="disciplineId" name="disciplineId" required>
      <option value="">— оберіть —</option>
      <c:forEach var="d" items="${disciplines}">
        <option value="${d.id}" ${disciplineId == d.id ? 'selected' : ''}><c:out value="${d.name}"/></option>
      </c:forEach>
    </select>
  </div>
  <button type="submit" class="btn">Сформувати</button>
</form>

<c:if test="${not empty book}">
  <div class="card">
    <strong>Група:</strong> <c:out value="${book.group.name}"/> ·
    <strong>Дисципліна:</strong> <c:out value="${book.discipline.name}"/> ·
    <strong>Контроль:</strong> <c:out value="${book.discipline.controlType.title}"/> ·
    <strong>Кредити:</strong> <c:out value="${book.discipline.credits}"/>
  </div>
  <div class="table-wrap">
    <table>
      <thead>
        <tr><th class="num">№</th><th>ПІБ</th><th>Залікова</th><th class="num">Бали</th><th>ECTS</th><th>Дата</th><th>Примітка</th></tr>
      </thead>
      <tbody>
        <c:forEach var="r" items="${book.rows}" varStatus="st">
          <tr>
            <td class="num"><c:out value="${st.count}"/></td>
            <td><c:out value="${r.studentName}"/></td>
            <td><c:out value="${r.recordBookNo}"/></td>
            <td class="num">
              <c:choose>
                <c:when test="${r.graded}"><span class="badge ${r.passed ? '' : 'fail'}"><c:out value="${r.score}"/></span></c:when>
                <c:otherwise><span class="badge none">—</span></c:otherwise>
              </c:choose>
            </td>
            <td><c:out value="${r.ects}"/></td>
            <td><fmt:formatDate value="${r.gradeDateUtil}" pattern="dd.MM.yyyy"/></td>
            <td><c:out value="${r.note}"/></td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <c:if test="${empty book.rows}"><div class="empty">У групі немає студентів.</div></c:if>
  </div>
  <p class="no-print"><a href="#" class="btn secondary js-print">Друкувати</a></p>
</c:if>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
