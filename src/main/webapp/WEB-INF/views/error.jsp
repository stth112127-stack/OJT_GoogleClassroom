<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Error - Google Classroom</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f6f9;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }
        .card {
            background: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
            width: 400px;
            text-align: center;
        }
        h2 { color: #d93025; }
        p { color: #5f6368; }
        a {
            display: inline-block;
            margin-top: 16px;
            color: #1a73e8;
            text-decoration: none;
        }
    </style>
</head>
<body>
    <div class="card">
        <h2>Something went wrong</h2>
        <p><c:out value="${errorMessage}"/></p>
        <c:choose><c:when test="${not empty sessionScope.loggedInUser}"><a href="${pageContext.request.contextPath}/classroom/dashboard">Back to classroom</a></c:when><c:otherwise><a href="${pageContext.request.contextPath}/login">Back to login</a></c:otherwise></c:choose>
    </div>
</body>
</html>