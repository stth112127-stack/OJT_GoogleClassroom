<%@ page contentType="text/html;charset=UTF-8" language="java"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%
    response.setHeader("Cache-Control",
        "no-cache, no-store, must-revalidate");

    response.setHeader("Pragma", "no-cache");

    response.setDateHeader("Expires", 0);
%>
<!DOCTYPE html>

<html>

<head>

<title>Home - Classroom</title>

<style>
* {
	box-sizing: border-box;
	margin: 0;
	padding: 0;
	font-family: 'Segoe UI', Roboto, Arial, sans-serif;
}

body {
	background-color: #ffffff;
	color: #3c4043;
	overflow-x: hidden;
}

/* Navbar Styles */
.navbar {
	height: 64px;
	background: #fff;
	border-bottom: 1px solid #e0e0e0;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 20px;
	position: fixed;
	top: 0;
	width: 100%;
	z-index: 1000;
}

.nav-left, .nav-right {
	display: flex;
	align-items: center;
	gap: 15px;
}

.logo {
	display: flex;
	align-items: center;
	gap: 8px;
	font-size: 21px;
	color: #5f6368;
	font-weight: 500;
}

.icon-btn {
	background: none;
	border: none;
	font-size: 20px;
	cursor: pointer;
	width: 40px;
	height: 40px;
	border-radius: 50%;
	color: #5f6368;
	display: flex;
	align-items: center;
	justify-content: center;
}

.icon-btn:hover {
	background-color: #f1f3f4;
}

.plus-btn {
	font-size: 26px;
}

.user-badge {
	width: 34px;
	height: 34px;
	border-radius: 50%;
	background: #1a73e8;
	color: white;
	display: flex;
	align-items: center;
	justify-content: center;
	font-weight: bold;
}

.logout-link {
	color: #d93025;
	text-decoration: none;
	font-size: 14px;
	font-weight: 500;
}

.dropdown {
	position: relative;
}

.dropdown-menu {
	display: none;
	position: absolute;
	right: 0;
	top: 45px;
	background: white;
	box-shadow: 0 2px 10px rgba(0, 0, 0, 0.15);
	border-radius: 8px;
	width: 160px;
	padding: 8px 0;
	z-index: 1001;
}

.dropdown-menu a {
	display: block;
	padding: 10px 20px;
	text-decoration: none;
	color: #3c4043;
	font-size: 14px;
}

.dropdown-menu a:hover {
	background-color: #f1f3f4;
}

/* Main Content Area - Sidebar ပွင့်နေစဉ် 280px ဖယ်ထားမည် */
.main-content {
	margin-left: 280px;
	margin-top: 64px;
	padding: 24px 40px;
	min-height: calc(100vh - 64px);
	transition: margin-left 0.2s ease;
}

/* Sidebar ပိတ်လိုက်ပါက (collapsed) Main Content ကို ဘယ်ဘက်သို့ 72px သို့ ကပ်ပေးမည် */
.main-content.expanded {
	margin-left: 72px;
}

/* Due Soon Box Styles */
.due-soon-box {
	border: 1px solid #dadce0;
	border-radius: 16px;
	padding: 20px 24px;
	margin-bottom: 24px;
	background: #fff;
	width: 100%;
}

.due-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.due-header h3 {
	font-size: 18px;
	font-weight: 500;
	color: #1f1f1f;
}

.view-todo-btn {
	border: 1px solid #747775;
	color: #0b57d0;
	background: #fff;
	padding: 8px 18px;
	border-radius: 20px;
	text-decoration: none;
	font-size: 14px;
	font-weight: 500;
}

.view-todo-btn:hover {
	background: #f0f4f9;
}

.due-empty {
	text-align: center;
	color: #5f6368;
	font-size: 14px;
	padding: 15px 0 5px 0;
}

.due-row {
	display: flex;
	gap: 12px;
	align-items: flex-start;
	padding: 12px 4px;
	border-top: 1px solid #f1f3f4;
	text-decoration: none;
	color: inherit;
}

.due-row:hover {
	background: #f8f9fa;
}

.due-row-dot {
	width: 10px;
	height: 10px;
	border-radius: 50%;
	background: #1a73e8;
	margin-top: 6px;
	flex-shrink: 0;
}

.due-row-title {
	display: block;
	font-size: 14px;
	font-weight: 500;
	color: #202124;
}

.due-row-meta {
	display: block;
	font-size: 12px;
	color: #5f6368;
	margin-top: 3px;
}

/* Classes Container & Cards Grid Layout */
.classes-container {
	border: 1px solid #dadce0;
	border-radius: 16px;
	padding: 28px;
	background: #fff;
	width: 100%;
}

.classes-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 24px;
}

.classes-header h3 {
	font-size: 22px;
	font-weight: 500;
}

.add-class-link {
	color: #0b57d0;
	text-decoration: none;
	font-weight: 500;
	font-size: 14px;
	cursor: pointer;
}

.add-class-link:hover {
	text-decoration: underline;
}

/* Class Cards Grid - Card တွေ တစ်ခုနဲ့တစ်ခု မတိမ်းမယိမ်း သပ်ရပ်စေရန် */
.class-grid {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(280px, 300px));
	gap: 24px;
	justify-content: flex-start;
}

.class-card {
	width: 100%;
	border: 1px solid #dadce0;
	border-radius: 12px;
	overflow: hidden;
	background: #fff;
	display: flex;
	flex-direction: column;
	transition: box-shadow 0.2s;
}

.class-card:hover {
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
}

.card-banner {
	height: 100px;
	padding: 16px;
	color: white;
	position: relative;
	background: linear-gradient(135deg, #1967d2, #4285f4);
}

.card-banner.banner-0 {
	background: linear-gradient(135deg, #f29900, #fbbc04);
}

.card-banner.banner-1 {
	background: linear-gradient(135deg, #1967d2, #669df6);
}

.card-banner.banner-2 {
	background: linear-gradient(135deg, #37474f, #607d8b);
}

.card-banner a {
	color: white;
	text-decoration: none;
}

.card-banner h4 {
	font-size: 20px;
	font-weight: 500;
	margin-bottom: 4px;
}

.card-banner p {
	font-size: 13px;
	opacity: 0.9;
}

.teacher-avatar {
	width: 64px;
	height: 64px;
	border-radius: 50%;
	background: #5c6bc0;
	color: white;
	font-size: 26px;
	display: flex;
	align-items: center;
	justify-content: center;
	position: absolute;
	right: 16px;
	bottom: -32px;
	border: 2px solid white;
}

.card-body {
	height: 110px;
	padding: 16px;
	font-size: 13px;
	color: #5f6368;
}

.card-footer {
	border-top: 1px solid #e0e0e0;
	padding: 8px 16px;
	display: flex;
	justify-content: flex-end;
	color: #5f6368;
}

/* Modals */
.modal {
	display: none;
	position: fixed;
	top: 0;
	left: 0;
	width: 100%;
	height: 100%;
	background: rgba(0, 0, 0, 0.5);
	justify-content: center;
	align-items: center;
	z-index: 2000;
}

.modal-content {
	background: white;
	padding: 24px;
	border-radius: 12px;
	width: 400px;
}

.modal-content input {
	width: 100%;
	padding: 10px;
	margin: 6px 0 14px 0;
	border: 1px solid #dadce0;
	border-radius: 6px;
}

.modal-actions {
	display: flex;
	justify-content: flex-end;
	gap: 10px;
}

.btn-primary {
	background: #1a73e8;
	color: white;
	border: none;
	padding: 8px 18px;
	border-radius: 6px;
	cursor: pointer;
}

.btn-cancel {
	background: transparent;
	color: #5f6368;
	border: none;
	padding: 8px 14px;
	cursor: pointer;
}

/* Teaching / Enrolled Pill Toggle Tabs ပုံစံ */
.filter-tabs-container {
	display: inline-flex;
	background: #f1f3f4;
	border-radius: 24px;
	padding: 4px;
	margin-bottom: 20px;
}

.filter-tab {
	padding: 8px 24px;
	border-radius: 20px;
	text-decoration: none;
	color: #3c4043;
	font-size: 14px;
	font-weight: 500;
	transition: background 0.2s, color 0.2s;
}

.filter-tab.active {
	background: #c2e7ff;
	color: #001d35;
	font-weight: 600;
}
</style>

<%@ include file="classroom-style.jsp"%>

</head>

<body>

	<!-- ၁. Navbar -->

	<%@ include file="navbar.jsp"%>

	<!-- ၂. Sidebar -->

	<%@ include file="sidebar.jsp"%>

	<!-- ၃. Dynamic Main Content -->

	<main id="mainContent" class="main-content">

		<c:if test="${param.error == 'invalidCode'}">

			<div
				style="background-color: #fce8e6; color: #c5221f; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #fad2cf;">

				Invalid Class Code or you have already joined this class!</div>

		</c:if>

		<c:if test="${param.error == 'invalidClass'}">

			<div
				style="background-color: #fce8e6; color: #c5221f; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #fad2cf;">

				Class name is required and must be at most 100 characters.</div>

		</c:if>

		<c:if test="${param.error == 'invalidMaterial'}">

			<div
				style="background-color: #fce8e6; color: #c5221f; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #fad2cf;">

				Material could not be saved. Check title (required, max 200 chars),
				link format (http/https), and uploaded file types/sizes.</div>

		</c:if>

		<c:if test="${param.materialUpdated == '1'}">

			<div
				style="background-color: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #ceead6;">

				Material updated.</div>

		</c:if>

		<c:if test="${param.materialDeleted == '1'}">

			<div
				style="background-color: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #ceead6;">

				Material deleted.</div>

		</c:if>

		<c:if test="${param.error == 'classNotFound'}">

			<div role="alert"
				style="background-color: #fce8e6; color: #c5221f; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #fad2cf;">

				Class not found.</div>

		</c:if>

		<c:if test="${param.error == 'joinRequired'}">

			<div role="alert"
				style="background-color: #fce8e6; color: #c5221f; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #fad2cf;">

				You need to join first.</div>

		</c:if>

		<c:if test="${param.updated == '1'}">

			<div
				style="background-color: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #ceead6;">

				Classroom details updated.</div>

		</c:if>

		<c:if test="${param.codeReset == '1'}">

			<div
				style="background-color: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #ceead6;">

				Class code has been reset. Share the new code with students.</div>

		</c:if>

		<c:if test="${param.memberRemoved == '1'}">

			<div
				style="background-color: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #ceead6;">

				Selected student(s) removed from the class.</div>

		</c:if>

		<c:if test="${param.unenrolled == '1'}">

			<div
				style="background-color: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; border: 1px solid #ceead6;">

				You have left the classroom.</div>

		</c:if>

		<c:choose>

			<c:when test="${param.page == 'home' || empty param.page}">

				<%-- Pending invitations: visible even before first enrollment --%>

				<c:if test="${not empty myPendingInvitations}">

					<section class="classes-container" style="margin-bottom: 24px;">

						<h3 style="margin-bottom: 16px;">Class invitations</h3>

						<div class="class-grid">

							<c:forEach var="inv" items="${myPendingInvitations}">

								<div class="class-card">

									<div class="card-banner">

										<h4>
											<c:out value="${inv.className}" />
										</h4>

										<p>
											<c:out value="${inv.invitedByName}" />
										</p>

									</div>

									<div class="card-body" style="height: auto; min-height: 90px;">

										<c:out value="${inv.invitedByName}" />
										invited you to join this class.

										<p role="alert" class="inv-response-error"
											style="color: #c5221f; margin-top: 8px;"></p>

									</div>

									<div class="card-footer" style="gap: 8px;">

										<button type="button" class="btn-cancel"
											data-id="${inv.invitationId}"
											onclick="gcRespondInvitation(this, 'decline')">Decline</button>

										<button type="button" class="btn-primary"
											data-id="${inv.invitationId}"
											onclick="gcRespondInvitation(this, 'accept')">Join</button>

									</div>

								</div>

							</c:forEach>

						</div>

					</section>

				</c:if>



				<!-- Teaching / Enrolled Filter Tabs -->

				<c:if test="${hasTeaching or hasEnrolled}">

					<div class="filter-tabs-container">

						<c:if test="${hasTeaching}">

							<a href="?page=home&view=teaching"
								class="filter-tab ${activeView == 'teaching' ? 'active' : ''}">

								👨‍🏫 Teaching </a>

						</c:if>

						<c:if test="${hasEnrolled}">

							<a href="?page=home&view=enrolled"
								class="filter-tab ${activeView == 'enrolled' ? 'active' : ''}">

								🎓 Enrolled </a>

						</c:if>

					</div>

					<!-- Due soon / Recently due Box -->

					<div class="due-soon-box">

						<div class="due-header">

							<h3>${activeView == 'teaching' ? 'Recently due' : 'Due soon'}</h3>

							<a
								href="${activeView == 'teaching' ? '?page=todo&amp;tab=toreview' : '?page=todo'}"
								class="view-todo-btn">${activeView == 'teaching' ? 'View to-review' : 'View to-do'}</a>

						</div>

						<div class="due-empty"
							<c:if test="${not empty homeDueItems}">hidden</c:if>>You
							don't have any work due in the next seven days.</div>

						<c:forEach var="item" items="${homeDueItems}">

							<a class="due-row"
								href="${pageContext.request.contextPath}/classroom/classwork?id=${item.assignmentId}">

								<span class="due-row-dot"></span> <span class="due-row-body">

									<span class="due-row-title"><c:out value="${item.title}" /></span>

									<span class="due-row-meta"> <c:out
											value="${item.classroomName}" /> · <c:choose>

											<c:when test="${item.type == 'QUIZ'}">Quiz</c:when>

											<c:when test="${item.type == 'QUESTION'}">Question</c:when>

											<c:otherwise>Assignment</c:otherwise>

										</c:choose> · Due <fmt:formatDate value="${item.dueDate}"
											pattern="MMM d, h:mm a" />

								</span>

							</span>

							</a>

						</c:forEach>

					</div>

				</c:if>

				<!-- Classes Section -->

				<div class="classes-container">

					<div class="classes-header">

						<h3>Classes</h3>

						<div>

							<span class="add-class-link" onclick="openModal('joinModal')"
								style="margin-right: 15px;">+ Join class</span> <span
								class="add-class-link" onclick="openModal('createModal')">+
								Create class</span>

						</div>

					</div>

					<c:if test="${not hasTeaching and not hasEnrolled}">

						<div class="due-empty">You haven't joined or created any
							classes yet.</div>

					</c:if>

					<div class="class-grid">

						<c:forEach var="cls" items="${classrooms}" varStatus="status">

							<c:if
								test="${not cls.archived and ((activeView == 'teaching' and cls.teacher.userId == sessionScope.loggedInUser.userId) or (activeView == 'enrolled' and cls.teacher.userId != sessionScope.loggedInUser.userId))}">

								<div class="class-card">

									<div class="card-banner banner-${status.index % 3}">

										<a href="?page=classroom&id=${cls.classroomId}">

											<h4>${cls.className}</h4>

											<p>${cls.section}</p>

											<p style="margin-top: 6px;">${cls.teacher.fullName}</p>

										</a>

										<div class="teacher-avatar">

											${cls.teacher.fullName.substring(0, 1).toUpperCase()}</div>

									</div>

									<div class="card-body">

										<p>
											<b>Subject:</b> ${cls.subject}
										</p>

										<p style="margin-top: 5px;">
											<b>Code:</b> <span style="color: #1a73e8; font-weight: bold;">${cls.classCode}</span>
										</p>

									</div>

									<div class="card-footer">

										<a href="?page=classroom&id=${cls.classroomId}"
											title="Open class"
											style="text-decoration: none; color: #5f6368;">📁</a>

									</div>

								</div>

							</c:if>

						</c:forEach>

					</div>

				</div>

			</c:when>

			<c:when test="${param.page == 'calendar'}">

				<div class="classes-container">

					<div
						style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 12px;">

						<h3>
							📅
							<c:out value="${calendarMonthLabel}" />
						</h3>

						<div
							style="display: flex; gap: 8px; align-items: center; flex-wrap: wrap;">

							<a class="view-todo-btn"
								href="?page=calendar&amp;year=${calendarPrevYear}&amp;month=${calendarPrevMonth}<c:if test="${not empty calendarClassId}">&amp;classroomId=${calendarClassId}</c:if>">‹
								Prev</a> <a class="view-todo-btn" href="?page=calendar">Today</a> <a
								class="view-todo-btn"
								href="?page=calendar&amp;year=${calendarNextYear}&amp;month=${calendarNextMonth}<c:if test="${not empty calendarClassId}">&amp;classroomId=${calendarClassId}</c:if>">Next
								›</a>

						</div>

					</div>

					<form method="get"
						style="margin-top: 14px; display: flex; gap: 8px; align-items: center; flex-wrap: wrap;">

						<input type="hidden" name="page" value="calendar"> <input
							type="hidden" name="year" value="${calendarYear}"> <input
							type="hidden" name="month" value="${calendarMonth}"> <label
							style="font-size: 12px; color: #5f6368;">Class</label> <select
							name="classroomId" class="gc-input" style="max-width: 280px;"
							onchange="this.form.submit()">

							<option value="">All classes</option>

							<c:forEach var="cls" items="${classrooms}">

								<option value="${cls.classroomId}"
									<c:if test="${calendarClassId == cls.classroomId}">selected</c:if>><c:out
										value="${cls.className}" /></option>

							</c:forEach>

						</select>

					</form>

					<table class="gc-calendar"
						style="width: 100%; border-collapse: collapse; margin-top: 16px; table-layout: fixed;">

						<thead>

							<tr>

								<c:forEach var="dow"
									items="${['Sun','Mon','Tue','Wed','Thu','Fri','Sat']}">

									<th
										style="padding: 8px; font-size: 12px; color: #5f6368; text-align: left; border-bottom: 1px solid #e0e0e0;"><c:out
											value="${dow}" /></th>

								</c:forEach>

							</tr>

						</thead>

						<tbody>

							<c:forEach var="cell" items="${calendarCells}" varStatus="cs">

								<c:if test="${cs.index % 7 == 0}">
									<tr>
								</c:if>

								<td
									style="border:1px solid #e8eaed;vertical-align:top;height:104px;padding:6px;${cell.inMonth ? '' : 'background:#fafafa;'}">

									<c:if test="${cell.inMonth}">

										<div
											style="font-size:12px;font-weight:${cell.today ? '700' : '400'};color:${cell.today ? '#0b57d0' : '#3c4043'};">

											<c:out value="${cell.day}" />

										</div>

										<c:forEach var="ev" items="${cell.events}">

											<a
												href="${pageContext.request.contextPath}/classroom/classwork?id=${ev.assignmentId}"
												title="<c:out value='${ev.classroomName}'/>"
												style="display: block; margin-top: 4px; background: #e8f0fe; color: #174ea6; border-radius: 4px; padding: 2px 4px; font-size: 11px; text-decoration: none; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">

												<c:out value="${ev.title}" />

											</a>

										</c:forEach>

									</c:if>

								</td>

								<c:if test="${cs.index % 7 == 6}">
									</tr>
								</c:if>

							</c:forEach>

						</tbody>

					</table>

				</div>

			</c:when>

			<c:when test="${param.page == 'todo'}">

				<div class="classes-container">

					<div
						style="display: flex; gap: 8px; flex-wrap: wrap; align-items: center;">

						<a href="?page=todo"
							class="filter-tab ${param.tab != 'toreview' ? 'active' : ''}"
							style="text-decoration: none; padding: 8px 20px; border-radius: 20px;">To-do</a>

						<a href="?page=todo&amp;tab=toreview"
							class="filter-tab ${param.tab == 'toreview' ? 'active' : ''}"
							style="text-decoration: none; padding: 8px 20px; border-radius: 20px;">To-review</a>

					</div>

					<c:choose>

						<c:when test="${param.tab == 'toreview'}">

							<h3 style="margin-top: 18px;">📝 To-review</h3>

							<c:choose>

								<c:when test="${empty reviewItems}">

									<div class="due-empty">Nothing to review right now.</div>

								</c:when>

								<c:otherwise>

									<c:forEach var="item" items="${reviewItems}">

										<a class="due-row"
											href="${pageContext.request.contextPath}/classroom/classwork?id=${item.assignmentId}">

											<span class="due-row-dot" style="background: #e37400;"></span>

											<span class="due-row-body"> <span
												class="due-row-title"><c:out value="${item.title}" /></span>

												<span class="due-row-meta"> <c:out
														value="${item.classroomName}" /> · <c:out
														value="${item.count}" /> to review <c:if
														test="${not empty item.dueDate}"> · Due <fmt:formatDate
															value="${item.dueDate}" pattern="MMM d, h:mm a" />
													</c:if>

											</span>

										</span>

										</a>

									</c:forEach>

								</c:otherwise>

							</c:choose>

						</c:when>

						<c:otherwise>

							<h3 style="margin-top: 18px;">📋 To-do</h3>

							<c:choose>

								<c:when test="${empty todoItems}">

									<div class="due-empty">Nice work — nothing assigned to
										you right now.</div>

								</c:when>

								<c:otherwise>

									<c:forEach var="item" items="${todoItems}">

										<a class="due-row"
											href="${pageContext.request.contextPath}/classroom/classwork?id=${item.assignmentId}">

											<span class="due-row-dot"
											style="background:${item.missing ? '#c5221f' : '#1a73e8'};"></span>

											<span class="due-row-body"> <span
												class="due-row-title"><c:out value="${item.title}" />

													<c:if test="${item.missing}">
														<span style="color: #c5221f; font-weight: 500;"> ·
															Missing</span>
													</c:if> </span> <span class="due-row-meta"> <c:out
														value="${item.classroomName}" /> · <c:choose>

														<c:when test="${item.type == 'QUIZ'}">Quiz</c:when>

														<c:when test="${item.type == 'QUESTION'}">Question</c:when>

														<c:otherwise>Assignment</c:otherwise>

													</c:choose> <c:if test="${not empty item.dueDate}"> · Due <fmt:formatDate
															value="${item.dueDate}" pattern="MMM d, h:mm a" />
													</c:if>

											</span>

										</span>

										</a>

									</c:forEach>

								</c:otherwise>

							</c:choose>

						</c:otherwise>

					</c:choose>

				</div>

			</c:when>

			<c:when test="${param.page == 'classroom'}">

				<jsp:include page="classroom-detail.jsp" />

			</c:when>

			<c:when test="${param.page == 'archived'}">

				<div class="classes-container">

					<h3>📁 Archived classes</h3>

					<c:choose>

						<c:when test="${empty archivedClasses}">

							<p style="color: #5f6368; margin-top: 12px;">No archived
								classes.</p>

						</c:when>

						<c:otherwise>

							<p style="color: #5f6368; margin-top: 8px; font-size: 13px;">Archived
								classes keep all assignments, grades and members. Unarchive to
								use them again.</p>

							<div class="class-grid" style="margin-top: 16px;">

								<c:forEach var="cls" items="${archivedClasses}"
									varStatus="status">

									<div class="class-card">

										<div class="card-banner banner-${status.index % 3}"
											style="cursor: default;">

											<h4>
												<c:out value="${cls.className}" />
											</h4>

											<p>
												<c:out value="${cls.section}" />
											</p>

											<p style="margin-top: 6px;">
												<c:out value="${cls.teacher.fullName}" />
											</p>

										</div>

										<div class="card-body">

											<c:if
												test="${cls.teacher.userId == sessionScope.loggedInUser.userId}">

												<form method="post"
													action="${pageContext.request.contextPath}/classroom/unarchive"
													style="margin: 0;">

													<input type="hidden" name="classroomId"
														value="${cls.classroomId}">

													<button type="submit" class="btn-primary"
														style="padding: 8px 16px;">Restore class</button>

												</form>

											</c:if>

										</div>

										<div class="card-footer">

											<a href="?page=classroom&amp;id=${cls.classroomId}"
												title="View class"
												style="text-decoration: none; color: #5f6368;">👁 View</a>

										</div>

									</div>

								</c:forEach>

							</div>

						</c:otherwise>

					</c:choose>

				</div>

			</c:when>

			<c:when test="${param.page == 'settings'}">



				<jsp:include page="settings.jsp" />



			</c:when>

		</c:choose>

		<c:if test="${param.error == 'invalidAnnouncement'}">

			<div
				style="background: #fce8e6; color: #c5221f; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px;">

				Announcement could not be posted. Please check content, recipients
				and link.</div>

		</c:if>

		<c:if test="${param.announcementCreated == '1'}">

			<div
				style="background: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px;">

				Announcement posted successfully.</div>

		</c:if>

	</main>

	<!-- Create Class Modal -->

	<div id="createModal" class="modal">

		<div class="modal-content">

			<h3>Create class</h3>

			<form action="${pageContext.request.contextPath}/classroom/create"
				method="post">

				<input type="text" name="className"
					placeholder="Class name (required)" required> <input
					type="text" name="section" placeholder="Section"> <input
					type="text" name="subject" placeholder="Subject"> <input
					type="text" name="room" placeholder="Room">

				<div class="modal-actions">

					<button type="button" class="btn-cancel"
						onclick="closeModal('createModal')">Cancel</button>

					<button type="submit" class="btn-primary">Create</button>

				</div>

			</form>

		</div>

	</div>

	<!-- Join Class Modal -->

	<div id="joinModal" class="modal">

		<div class="modal-content">

			<h3>Join class</h3>

			<form action="${pageContext.request.contextPath}/classroom/join"
				method="post">

				<input type="text" name="classCode" placeholder="Class code"
					required>

				<div class="modal-actions">

					<button type="button" class="btn-cancel"
						onclick="closeModal('joinModal')">Cancel</button>

					<button type="submit" class="btn-primary">Join</button>

				</div>

			</form>

		</div>

	</div>

	<script>

    // Page load ဖြစ်တဲ့အခါ LocalStorage ထဲမှာ 'sidebarState' က 'collapsed' ဖြစ်နေရင် Sidebar ကို ပိတ်ပေးထားမည်

    window.addEventListener('DOMContentLoaded', (event) => {

        const sidebarState = localStorage.getItem('sidebarState');

        if (sidebarState === 'collapsed') {

            document.getElementById('sidebar').classList.add('collapsed');

            document.getElementById('mainContent').classList.add('expanded');

        }

    });

    // ☰ ခလုတ်ကို နှိပ်တဲ့အခါ အခြေအနေကို LocalStorage ထဲ မှတ်သားမည်

    function toggleSidebar() {

        const sidebar = document.getElementById('sidebar');

        const mainContent = document.getElementById('mainContent');

        sidebar.classList.toggle('collapsed');

        mainContent.classList.toggle('expanded');

        if (sidebar.classList.contains('collapsed')) {

            localStorage.setItem('sidebarState', 'collapsed');

        } else {

            localStorage.setItem('sidebarState', 'expanded');

        }

    }

    function togglePlusMenu() {

        const menu = document.getElementById('plusDropdown');

        menu.style.display = (menu.style.display === 'block') ? 'none' : 'block';

    }

    function openModal(id) { document.getElementById(id).style.display = 'flex'; }

    function closeModal(id) { document.getElementById(id).style.display = 'none'; }

</script>



	<script>

async function gcRespondInvitation(button, action) {

    if (action !== 'accept' && action !== 'decline') return;

    if (action === 'decline' && !confirm('Decline this invitation?')) return;

    const card = button.closest('.class-card');

    const buttons = card.querySelectorAll('button');

    const error = card.querySelector('.inv-response-error');

    buttons.forEach(b => b.disabled = true);

    error.textContent = '';

    try {

        const params = new URLSearchParams();

        params.set('invitationId', button.dataset.id);

        const response = await fetch('${pageContext.request.contextPath}/classroom/invitations/' + action, {

            method: 'POST', credentials: 'same-origin',

            headers: {'Content-Type': 'application/x-www-form-urlencoded'},

            body: params.toString()

        });

        const data = await response.json().catch(() => null);

        if (!response.ok || !data || !data.success) {

            throw new Error(data && data.message ? data.message : 'Request failed. Please sign in again or retry.');

        }

        window.location.href = '${pageContext.request.contextPath}/classroom/dashboard?page=home' + (action === 'accept' ? '&view=enrolled' : '');

    } catch (e) {

        error.textContent = e.message;

        buttons.forEach(b => b.disabled = false);

    }

}

</script>
<script>
    window.addEventListener("pageshow", function(event) {
        if (event.persisted) {
            window.location.reload();
        }
    });
</script>
</body>

</html>




