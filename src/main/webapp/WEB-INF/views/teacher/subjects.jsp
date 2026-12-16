<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/views/fragments/header.jsp">
  <jsp:param name="title" value="Мої дисципліни"/>
</jsp:include>
<h1>Мої дисципліни та групи</h1>
<div class="table-wrap">
  <table>
    <thead><tr><th>Група</th><th>Дисципліна</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="a" items="${assignments}">
        <tr>
          <td><c:out value="${a.groupName}"/></td>
          <td><c:out value="${a.disciplineName}"/></td>
          <td class="actions"><a class="btn small" href="${ctx}/teacher/grades?assignmentId=${a.id}">Виставити оцінки</a></td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty assignments}"><div class="empty">За вами ще не закріплено жодної дисципліни. Зверніться до адміністратора.</div></c:if>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
