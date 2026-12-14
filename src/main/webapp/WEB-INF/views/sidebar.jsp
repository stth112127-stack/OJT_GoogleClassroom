<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<aside id="sidebar" class="sidebar">
    <!-- Home Menu -->
    <a href="${pageContext.request.contextPath}/classroom/dashboard?page=home" class="menu-item ${param.page == 'home' || (empty param.page and empty selectedClass) ? 'active' : ''}" title="Home">
        <span class="menu-icon">🏠</span> 
        <span class="menu-text">Home</span>
    </a>

    <!-- Calendar Menu -->
    <a href="${pageContext.request.contextPath}/classroom/dashboard?page=calendar" class="menu-item ${param.page == 'calendar' ? 'active' : ''}" title="Calendar">
        <span class="menu-icon">📅</span> 
        <span class="menu-text">Calendar</span>
    </a>

    <div class="sidebar-divider"></div>

    <c:if test="${hasTeaching}">
    <!-- TEACHING SECTION -->
    <div class="menu-group-header" onclick="toggleTeachingList()" title="Teaching">
        <div style="display: flex; align-items: center; gap: 16px;">
            <span class="menu-icon">👨‍🏫</span> 
            <span class="menu-text">Teaching</span>
        </div>
        <span id="teachingArrow" class="arrow-icon">▲</span>
    </div>

    <div id="teachingList" class="submenu-container">
        <a href="${pageContext.request.contextPath}/classroom/dashboard?page=todo&amp;tab=toreview" class="menu-item submenu-item ${param.page == 'todo' && param.tab == 'toreview' ? 'active' : ''}" title="To-review">
            <span class="menu-icon">📝</span> 
            <span class="menu-text">To-review</span>
        </a>

        <!-- ဆရာလုပ်ထားသော Classes များ -->
        <c:forEach var="cls" items="${teachingClasses}" varStatus="status">
            <c:if test="${cls.teacher.userId == sessionScope.loggedInUser.userId}">
                <a href="${pageContext.request.contextPath}/classroom/dashboard?page=classroom&amp;id=${cls.classroomId}" 
                   class="menu-item submenu-item class-link ${not empty selectedClass and selectedClass.classroomId == cls.classroomId ? 'active' : ''}" 
                   title="${cls.className}">
                    <span class="class-avatar color-${status.index % 3}">
                        ${cls.className.substring(0, 1).toUpperCase()}
                    </span>
                    <div class="class-info menu-text">
                        <div class="class-title">${cls.className}</div>
                        <div class="class-sub">${cls.section}</div>
                    </div>
                </a>
            </c:if>
        </c:forEach>
    </div>

    <div class="sidebar-divider"></div>

    </c:if>
    <c:if test="${hasEnrolled}">
    <!-- ENROLLED SECTION -->
    <div class="menu-group-header" onclick="toggleEnrolledList()" title="Enrolled">
        <div style="display: flex; align-items: center; gap: 16px;">
            <span class="menu-icon">🎓</span> 
            <span class="menu-text">Enrolled</span>
        </div>
        <span id="enrolledArrow" class="arrow-icon">▲</span>
    </div>

    <div id="enrolledList" class="submenu-container">
        <a href="${pageContext.request.contextPath}/classroom/dashboard?page=todo" class="menu-item submenu-item ${param.page == 'todo' && empty param.tab ? 'active' : ''}" title="To-do">
            <span class="menu-icon">📋</span> 
            <span class="menu-text">To-do</span>
        </a>

        <!-- ကျောင်းသားအဖြစ် Join ထားသော Classes များ -->
        <c:forEach var="cls" items="${enrolledClasses}" varStatus="status">
            <c:if test="${cls.teacher.userId != sessionScope.loggedInUser.userId}">
                <a href="${pageContext.request.contextPath}/classroom/dashboard?page=classroom&amp;id=${cls.classroomId}" 
                   class="menu-item submenu-item class-link ${not empty selectedClass and selectedClass.classroomId == cls.classroomId ? 'active' : ''}" 
                   title="${cls.className}">
                    <span class="class-avatar color-${status.index % 3}">
                        ${cls.className.substring(0, 1).toUpperCase()}
                    </span>
                    <div class="class-info menu-text">
                        <div class="class-title">${cls.className}</div>
                        <div class="class-sub">${cls.section}</div>
                    </div>
                </a>
            </c:if>
        </c:forEach>
    </div>

    <div class="sidebar-divider"></div>

    </c:if>
    <!-- Archived Classes & Settings -->
    <a href="${pageContext.request.contextPath}/classroom/dashboard?page=archived" class="menu-item ${param.page == 'archived' ? 'active' : ''}" title="Archived classes">
        <span class="menu-icon">📁</span> 
        <span class="menu-text">Archived classes</span>
    </a>
    <a href="${pageContext.request.contextPath}/classroom/dashboard?page=settings" class="menu-item ${param.page == 'settings' ? 'active' : ''}" title="Settings">
        <span class="menu-icon">⚙️</span> 
        <span class="menu-text">Settings</span>
    </a>
</aside>

<style>
    .sidebar {
        width: 280px;
        background: #fff;
        border-right: 1px solid #e0e0e0;
        position: fixed;
        top: 64px;
        left: 0;
        height: calc(100vh - 64px);
        padding: 12px 12px 12px 0;
        overflow-y: auto;
        transition: width 0.2s ease, padding 0.2s ease;
        z-index: 999;
    }
    .sidebar.collapsed {
        width: 72px;
        padding: 12px 0;
    }
    .sidebar.collapsed .menu-text,
    .sidebar.collapsed .class-info,
    .sidebar.collapsed .arrow-icon,
    .sidebar.collapsed .sidebar-divider,
    .sidebar.collapsed .menu-group-header {
        display: none !important;
    }
    .sidebar.collapsed .menu-item {
        width: 48px;
        height: 48px;
        margin: 4px auto;
        padding: 0;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
    }
    .sidebar.collapsed .menu-item.active {
        background-color: #c2e7ff;
    }
    .sidebar.collapsed .submenu-item {
        padding-left: 0;
    }

    /* General Menu Styles */
    .menu-item {
        display: flex;
        align-items: center;
        gap: 16px;
        padding: 10px 24px;
        text-decoration: none;
        color: #3c4043;
        font-size: 14px;
        font-weight: 500;
        border-radius: 0 25px 25px 0;
        margin-bottom: 2px;
        white-space: nowrap;
    }
    .menu-item:hover {
        background-color: #f1f3f4;
    }
    .menu-item.active {
        background-color: #c2e7ff;
        color: #001d35;
        font-weight: 600;
    }
    .menu-icon {
        font-size: 18px;
        width: 24px;
        text-align: center;
        flex-shrink: 0;
        display: flex;
        align-items: center;
        justify-content: center;
    }
    .sidebar-divider {
        border-top: 1px solid #e0e0e0;
        margin: 12px 0 12px 24px;
    }
    .menu-group-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px 24px;
        font-size: 14px;
        font-weight: 500;
        color: #3c4043;
        cursor: pointer;
        border-radius: 0 25px 25px 0;
    }
    .menu-group-header:hover {
        background-color: #f1f3f4;
    }
    .arrow-icon {
        font-size: 10px;
        color: #5f6368;
    }
    .submenu-item {
        padding-left: 36px;
    }
    .class-avatar {
        width: 28px;
        height: 28px;
        border-radius: 50%;
        color: white;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 13px;
        font-weight: 500;
        flex-shrink: 0;
    }
    .color-0 { background-color: #e37400; }
    .color-1 { background-color: #1967d2; }
    .color-2 { background-color: #1e8e3e; }
    .class-info { overflow: hidden; }
    .class-title { font-size: 14px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 160px; line-height: 1.2; }
    .class-sub { font-size: 11px; color: #5f6368; }
</style>

<script>
    function toggleTeachingList() {
        const list = document.getElementById('teachingList');
        const arrow = document.getElementById('teachingArrow');
        if (!list || !arrow) return;
        if (list.style.display === 'none') {
            list.style.display = 'block';
            arrow.innerText = '▲';
        } else {
            list.style.display = 'none';
            arrow.innerText = '▼';
        }
    }

    function toggleEnrolledList() {
        const list = document.getElementById('enrolledList');
        const arrow = document.getElementById('enrolledArrow');
        if (!list || !arrow) return;
        if (list.style.display === 'none') {
            list.style.display = 'block';
            arrow.innerText = '▲';
        } else {
            list.style.display = 'none';
            arrow.innerText = '▼';
        }
    }
</script>


ျ

