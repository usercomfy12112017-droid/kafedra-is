<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Звіт"/>
</jsp:include>
<h1>Звіт про успішність груп</h1>
<div class="table-wrap">
  <table>
    <thead>
      <tr><th>Група</th><th>Дисципліна</th><th class="num">Студентів</th><th class="num">Оцінено</th><th class="num">Середній бал</th><th class="num">Не склали</th></tr>
    </thead>
    <tbody>
      <c:forEach var="s" items="${stats}">
        <tr>
          <td><c:out value="${s.groupName}"/></td>
          <td><c:out value="${s.disciplineName}"/></td>
          <td class="num"><c:out value="${s.studentCount}"/></td>
          <td class="num"><c:out value="${s.gradedCount}"/></td>
          <td class="num"><fmt:formatNumber value="${s.avgScore}" minFractionDigits="1" maxFractionDigits="1"/></td>
          <td class="num"><c:out value="${s.failedCount}"/></td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty stats}"><div class="empty">Даних для звіту ще немає: закріпіть викладачів за групами.</div></c:if>
</div>
<p class="hint">Середній бал обчислюється лише за виставленими оцінками. «Не склали» — оцінки нижче 60 балів.</p>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
