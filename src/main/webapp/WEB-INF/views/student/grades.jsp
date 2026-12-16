<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Моя успішність"/>
</jsp:include>
<h1>Моя успішність</h1>
<div class="card">
  <strong><c:out value="${record.student.fullName}"/></strong> ·
  група <c:out value="${record.student.groupName}"/> ·
  залікова книжка <c:out value="${record.student.recordBookNo}"/>
</div>
<div class="stat-grid">
  <div class="stat">
    <div class="value"><fmt:formatNumber value="${record.weightedAverage}" minFractionDigits="1" maxFractionDigits="1"/></div>
    <div class="label">Середньозважений бал</div>
  </div>
  <div class="stat">
    <div class="value"><c:out value="${record.earnedCredits}"/> / <c:out value="${record.totalCredits}"/></div>
    <div class="label">Зароблено / всього кредитів</div>
  </div>
  <div class="stat">
    <div class="value"><c:out value="${record.rows.size()}"/></div>
    <div class="label">Оцінених дисциплін</div>
  </div>
</div>
<div class="table-wrap">
  <table>
    <thead>
      <tr><th class="num">Сем.</th><th>Дисципліна</th><th>Контроль</th><th class="num">Кредити</th><th class="num">Бали</th><th>ECTS</th><th>Оцінка</th><th>Дата</th><th>Викладач</th></tr>
    </thead>
    <tbody>
      <c:forEach var="r" items="${record.rows}">
        <tr>
          <td class="num"><c:out value="${r.semester}"/></td>
          <td><c:out value="${r.disciplineName}"/></td>
          <td><c:out value="${r.controlType.title}"/></td>
          <td class="num"><c:out value="${r.credits}"/></td>
          <td class="num"><span class="badge ${r.passed ? '' : 'fail'}"><c:out value="${r.score}"/></span></td>
          <td><c:out value="${r.ects}"/></td>
          <td><c:out value="${r.national}"/></td>
          <td><fmt:formatDate value="${r.gradeDateUtil}" pattern="dd.MM.yyyy"/></td>
          <td><c:out value="${r.teacherName}"/></td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty record.rows}"><div class="empty">Оцінок ще немає.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
