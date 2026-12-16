<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${param.title}"/> — ІС кафедри</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
  <script src="${ctx}/js/app.js" defer></script>
</head>
<body>
<header class="topbar">
  <a class="brand" href="${ctx}/home">ІС кафедри</a>
  <c:if test="${not empty sessionScope.user}">
    <input type="checkbox" id="nav-toggle" class="nav-toggle">
    <label for="nav-toggle" class="burger" aria-label="Меню">&#9776;</label>
    <nav class="menu">
      <c:if test="${sessionScope.user.admin}">
        <a href="${ctx}/admin/students">Студенти</a>
        <a href="${ctx}/admin/groups">Групи</a>
        <a href="${ctx}/admin/teachers">Викладачі</a>
        <a href="${ctx}/admin/disciplines">Дисципліни</a>
        <a href="${ctx}/admin/assignments">Закріплення</a>
      </c:if>
      <c:if test="${sessionScope.user.teacher}">
        <a href="${ctx}/teacher/grades">Мої дисципліни</a>
      </c:if>
      <c:if test="${sessionScope.user.student}">
        <a href="${ctx}/student/grades">Моя успішність</a>
      </c:if>
      <c:if test="${sessionScope.user.admin or sessionScope.user.teacher}">
        <a href="${ctx}/staff/students">Пошук студента</a>
        <a href="${ctx}/staff/sheet">Відомість</a>
        <a href="${ctx}/staff/report">Звіт</a>
      </c:if>
    </nav>
    <div class="userbox">
      <span>
        <a href="${ctx}/profile/password" title="Змінити пароль"><c:out value="${sessionScope.user.displayName}"/></a>
        <span class="role">(<c:out value="${sessionScope.user.role.title}"/>)</span>
      </span>
      <form class="inline" method="post" action="${ctx}/logout">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <button type="submit" class="link-btn">Вийти</button>
      </form>
    </div>
  </c:if>
</header>
<main class="container">
  <c:if test="${not empty requestScope.flash}">
    <div class="alert ok" role="status"><c:out value="${requestScope.flash}"/></div>
  </c:if>
  <c:if test="${not empty requestScope.flashError}">
    <div class="alert err" role="alert"><c:out value="${requestScope.flashError}"/></div>
  </c:if>
