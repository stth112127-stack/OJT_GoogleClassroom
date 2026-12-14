<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Notifications - Classroom</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: 'Segoe UI', Roboto, Arial, sans-serif; background: #f8f9fa; color: #202124; }
        .nt-shell { max-width: 760px; margin: 0 auto; padding: 28px 16px 80px; }
        .nt-card { background: #fff; border: 1px solid #dadce0; border-radius: 12px; overflow: hidden; }
        .nt-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 18px 20px; border-bottom: 1px solid #e0e0e0; flex-wrap: wrap; }
        .nt-head h1 { font-size: 21px; font-weight: 500; margin: 0; }
        .nt-item { display: flex; gap: 14px; padding: 16px 20px; border-bottom: 1px solid #f1f3f4; text-decoration: none; color: inherit; }
        .nt-item:last-child { border-bottom: 0; }
        .nt-item:hover { background: #f8f9fa; }
        .nt-item.unread { background: #e8f0fe33; }
        .nt-dot { width: 10px; height: 10px; border-radius: 50%; background: #0b57d0; margin-top: 7px; flex-shrink: 0; }
        .nt-dot.read { background: #dadce0; }
        .nt-body { flex: 1; min-width: 0; }
        .nt-title { font-weight: 500; font-size: 14px; color: #202124; }
        .nt-msg { font-size: 13px; color: #5f6368; margin-top: 3px; overflow-wrap: anywhere; }
        .nt-time { font-size: 12px; color: #80868b; margin-top: 5px; }
        .nt-actions { display: flex; gap: 8px; align-items: center; }
        .nt-btn { border: 1px solid #dadce0; background: #fff; color: #0b57d0; border-radius: 18px; padding: 7px 14px; font-size: 13px; cursor: pointer; text-decoration: none; }
        .nt-btn.primary { background: #0b57d0; border-color: #0b57d0; color: #fff; }
        .nt-muted { color: #5f6368; font-size: 13px; }
        .nt-empty { padding: 48px 20px; text-align: center; color: #5f6368; }
        .nt-top { margin-bottom: 16px; }
        .nt-top a { color: #0b57d0; text-decoration: none; font-size: 14px; }
        .nt-mark { border: 0; background: none; color: #5f6368; font-size: 12px; cursor: pointer; padding: 4px; }
        .nt-mark:hover { color: #0b57d0; text-decoration: underline; }
        .nt-badge { display: inline-block; min-width: 20px; text-align: center; background: #0b57d0; color: #fff; border-radius: 10px; font-size: 11px; padding: 2px 6px; margin-left: 6px; }
    </style>
</head>
<body>
<div class="nt-shell">
    <div class="nt-top">
        <a href="${ctx}/classroom/dashboard">← Back to Classroom</a>
    </div>
    <div class="nt-card">
        <div class="nt-head">
            <h1>Notifications
                <c:if test="${unreadCount > 0}">
                    <span class="nt-badge"><c:out value="${unreadCount}"/></span>
                </c:if>
            </h1>
            <div class="nt-actions">
                <c:if test="${unreadCount > 0}">
                    <form method="post" action="${ctx}/classroom/notifications/read-all" style="margin:0;">
                        <button type="submit" class="nt-btn">Mark all as read</button>
                    </form>
                </c:if>
            </div>
        </div>
        <c:choose>
            <c:when test="${empty notifications}">
                <div class="nt-empty">
                    <div style="font-size:38px;margin-bottom:8px;">🔔</div>
                    <p>No notifications yet.</p>
                    <p class="nt-muted">You'll see assignment, quiz and grading updates here.</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="n" items="${notifications}">
                    <c:set var="target" value="${n.link}"/>
                    <c:choose>
                        <c:when test="${empty target}">
                            <c:set var="target" value="/classroom/dashboard"/>
                        </c:when>
                        <c:when test="${not fn:startsWith(target, '/')}">
                            <c:set var="target" value="/${target}"/>
                        </c:when>
                    </c:choose>
                    <a class="nt-item ${n.read ? '' : 'unread'}" href="<c:out value='${ctx}${target}'/>">
                        <span class="nt-dot ${n.read ? 'read' : ''}"></span>
                        <span class="nt-body">
                            <span class="nt-title"><c:out value="${n.title}"/></span>
                            <c:if test="${not empty n.message}">
                                <span class="nt-msg" style="display:block;"><c:out value="${n.message}"/></span>
                            </c:if>
                            <span class="nt-time" style="display:block;">
                                <c:out value="${n.type}"/> ·
                                <fmt:formatDate value="${n.createdAt}" pattern="MMM d, yyyy h:mm a"/>
                            </span>
                        </span>
                    </a>
                    <c:if test="${not n.read}">
                        <div style="padding:0 20px 12px 44px;margin-top:-8px;">
                            <form method="post" action="${ctx}/classroom/notifications/read" style="margin:0;">
                                <input type="hidden" name="notificationId" value="${n.notificationId}">
                                <button type="submit" class="nt-mark">Mark as read</button>
                            </form>
                        </div>
                    </c:if>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</div>
</body>
</html>
