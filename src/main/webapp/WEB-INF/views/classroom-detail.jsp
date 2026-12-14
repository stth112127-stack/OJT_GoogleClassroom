<%@ page contentType="text/html;charset=UTF-8"
         language="java" %>
<%@ taglib prefix="c"
           uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:url var="classUrl" value="/classroom/dashboard">
    <c:param name="page" value="classroom"/>
    <c:param name="id" value="${selectedClass.classroomId}"/>
</c:url>
<style>
.gc-topic-toolbar{display:flex;align-items:center;justify-content:space-between;gap:16px;margin:16px 0 28px;flex-wrap:wrap}
.gc-topic-filter{border:1px solid #747775;border-radius:5px;padding:0 12px 8px;margin:0;width:min(100%,360px);min-width:0}
.gc-topic-filter:focus-within{border:2px solid #0b57d0;padding:0 11px 7px}
.gc-topic-filter select:focus{outline:none!important;box-shadow:none!important}
.gc-topic-group[data-key="none"] .gc-topic-heading{display:none}
.gc-inline-topic{margin:0 0 16px;display:flex;gap:8px;flex-wrap:wrap}
.gc-inline-topic[hidden]{display:none!important}
.gc-inline-topic input{flex:1;min-width:100px;padding:10px;border:1px solid #747775;border-radius:4px}
.gc-topic-filter legend{font-size:13px;color:#0b57d0;padding:0 5px}
.gc-topic-filter select{width:100%;border:0;background:white;padding:10px 4px;font-size:17px;color:#202124;outline:none}
.gc-topic-group{margin:24px 0 32px}
.gc-topic-heading{display:flex;align-items:center;gap:12px;border-bottom:1px solid #c4c7c5;padding:12px 8px}
.gc-topic-heading h2{flex:1;margin:0;font-size:23px;font-weight:500;color:#202124;overflow-wrap:anywhere}
.gc-topic-toggle,.gc-topic-menu summary{border:0;background:transparent;cursor:pointer;font-size:24px;color:#444746;padding:8px;list-style:none}
.gc-topic-menu summary::-webkit-details-marker{display:none}
.gc-topic-menu{position:relative}
.gc-topic-menu div{position:absolute;right:0;top:100%;z-index:20;background:white;box-shadow:0 3px 12px #0003;border-radius:6px;min-width:140px;padding:6px}
.gc-topic-menu button{display:block;width:100%;text-align:left;border:0;background:white;padding:12px;cursor:pointer}
.gc-topic-menu button:hover{background:#f1f3f4}
.gc-topic-items .gc-topic-item{padding:18px 12px!important;border-top:0!important;border-bottom:1px solid #dadce0}
.gc-topic-group[hidden],.gc-topic-items[hidden],#gcTopicEmpty[hidden],#gcAssignmentSource[hidden],#gcMaterialSource[hidden],#gcCollapseTopics[hidden]{display:none!important}
</style>
<div class="gc-classroom">
    <c:if test="${selectedClass.archived}">
        <div class="gc-info-card" style="background:#fef7e0;color:#8a5a00;margin-bottom:12px;">
            This class is archived. It is read-only for students; restore it from Archived classes to use it again.
        </div>
    </c:if>
    <%-- CLASSROOM NAVIGATION TABS --%>
    <div class="gc-tabs">
        <a href="${classUrl}&tab=stream"
           class="gc-tab ${activeTab == 'stream' ? 'active' : ''}">
            Stream
        </a>
        <a href="${classUrl}&tab=classwork"
           class="gc-tab ${activeTab == 'classwork'
                         || activeTab == 'material' ? 'active' : ''}">
            Classwork
        </a>
        <a href="${classUrl}&tab=people"
           class="gc-tab ${activeTab == 'people' ? 'active' : ''}">
            People
        </a>
        <c:if test="${isTeacher}">
<a href="${classUrl}&tab=grades"
           class="gc-tab ${activeTab == 'grades' ? 'active' : ''}">
            Grades
        </a>
</c:if>
    </div>
    <c:choose>
        <%-- STREAM PAGE --%>
   
<c:when test="${activeTab == 'stream'}">

    <div class="gc-stream-page">

        <%-- CLASSROOM BANNER --%>

        <div class="gc-banner">

            <div class="gc-banner-content">
                <h1>
                    <c:out value="${selectedClass.className}"/>
                </h1>

                <p>
                    <c:out value="${selectedClass.section}"/>
                </p>
            </div>

            <div class="gc-banner-buttons">

               <c:if test="${isTeacher}">

    <button type="button"
            onclick="gcOpenAnnouncement()"
            style="
                width:100%;
                padding:20px;
                background:white;
                border:1px solid #dadce0;
                border-radius:12px;
                text-align:left;
                color:#5f6368;
                cursor:pointer;
                margin-bottom:20px;">

        Announce something to your class

    </button>

    <form method="post"
          action="${pageContext.request.contextPath}/classroom/archive"
          style="margin:0 0 20px;"
          onsubmit="return confirm('Archive this class? All work and grades are kept, and you can restore it later.');">
        <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">
        <button type="submit"
                style="width:100%;padding:12px;background:#fff;border:1px solid #dadce0;border-radius:12px;color:#5f6368;cursor:pointer;">
            Archive class
        </button>
    </form>

</c:if>
                <button type="button"
                        class="gc-circle-btn"
                        title="Class information"
                        onclick="gcOpenDialog('gcInfoDialog')">
                    ⓘ
                </button>

            </div>

        </div>

        <%-- STREAM TWO COLUMN LAYOUT --%>

        <div class="gc-stream-grid">

            <%-- LEFT COLUMN --%>

            <aside class="gc-stream-left">

                <%-- CLASS CODE --%>

             <c:if test="${isTeacher}">

    <div class="gc-info-card">

        <div class="gc-card-heading">

            <h3>Class code</h3>

            <div class="gc-code-dropdown">

                <button type="button"
                        class="gc-icon-button"
                        onclick="gcToggleCodeMenu(event)">
                    &#8942;
                </button>

                <div id="gcCodeMenu" class="gc-code-menu">

                    <c:if test="${selectedClass.classCodeEnabled}">

                        <button type="button"
                                onclick="gcCopyInviteLink()">
                            Copy class invite link
                        </button>

                        <button type="button"
                                onclick="gcCopyClassCode()">
                            Copy class code
                        </button>

                        <form method="post"
                              action="${pageContext.request.contextPath}/classroom/reset-code"
                              onsubmit="return confirm('Reset class code?');">

                            <input type="hidden"
                                   name="classroomId"
                                   value="${selectedClass.classroomId}">

                            <button type="submit">
                                Reset class code
                            </button>

                        </form>

                    </c:if>

                    <form method="post"
                          action="${pageContext.request.contextPath}/classroom/toggle-code">

                        <input type="hidden"
                               name="classroomId"
                               value="${selectedClass.classroomId}">

                        <input type="hidden"
                               name="enabled"
                               value="${not selectedClass.classCodeEnabled}">

                        <button type="submit">

                            <c:choose>
                                <c:when test="${selectedClass.classCodeEnabled}">
                                    Turn off
                                </c:when>
                                <c:otherwise>
                                    Turn on
                                </c:otherwise>
                            </c:choose>

                        </button>

                    </form>

                </div>

            </div>

        </div>

        <c:choose>

            <c:when test="${selectedClass.classCodeEnabled}">

                <div class="gc-code-row">

                    <span id="gcCurrentCode"
                          class="gc-class-code">

                        <c:out value="${selectedClass.classCode}"/>

                    </span>

                    <button type="button"
                            class="gc-expand-btn"
                            onclick="document.getElementById('gcCodePopup').showModal()">
                        &#x26F6;
                    </button>

                </div>

            </c:when>

            <c:otherwise>

                <p>Class code is turned off</p>

            </c:otherwise>

        </c:choose>

        <small id="gcCodeStatus"></small>

    </div>

    <dialog id="gcCodePopup" class="gc-dialog">

        <h2>Class code</h2>

        <div class="gc-large-code">
            <c:out value="${selectedClass.classCode}"/>
        </div>

        <div class="gc-dialog-actions">

            <button type="button"
                    class="gc-text-button"
                    onclick="gcCopyClassCode()">
                Copy
            </button>

            <button type="button"
                    class="gc-text-button"
                    onclick="document.getElementById('gcCodePopup').close()">
                Close
            </button>

        </div>

    </dialog>

</c:if>

                <%-- STUDENT ENROLLMENT --%>

                <%-- UPCOMING ASSIGNMENTS --%>

                <div class="gc-info-card gc-upcoming-card">

                    <h3>Upcoming</h3>

                    <div id="gcUpcomingList">

                        <p id="gcNoUpcoming">
                            No work due soon
                        </p>

                        <c:forEach var="as" items="${assignments}">

                            <c:if test="${not empty as.dueDate}">

                                <div class="gc-upcoming-item"
                                     data-due="<c:out value='${as.dueDate}'/>"
                                     hidden>

                                    <a href="${classUrl}&amp;tab=classwork">

                                        <c:out value="${as.title}"/>

                                    </a>

                                    <small>
                                        Due:
                                        <c:out value="${as.dueDate}"/>
                                    </small>

                                </div>

                            </c:if>

                        </c:forEach>

                    </div>

                    <div class="gc-view-all">

                        <a href="${classUrl}&amp;tab=classwork"
                           class="gc-text-button">
                            View all
                        </a>

                    </div>

                </div>

            </aside>

            <%-- RIGHT COLUMN --%>

            <main class="gc-stream-right">

                <%-- ANNOUNCEMENT BUTTONS --%>

              <c:if test="${isTeacher}">

    <div class="gc-announcement-actions">

        <button type="button"
                class="gc-announcement-btn"
                onclick="gcOpenAnnouncement()">

            &#9998; New announcement

        </button>
        <button type="button" class="gc-repost-btn" onclick="gcOpenRepost()">⇄ Repost</button>

    </div>


<%-- STREAM NOTICE --%>

                    <div id="gcStreamNotice"
                         class="gc-notice">

                        <button type="button"
                                class="gc-close-notice"
                                onclick="gcDismissNotice()">
                            ×
                        </button>

                        <h2>
                            You can customize how classwork
                            appears on the stream
                        </h2>

                        <p>
                            You can hide classwork or expand
                            it to show more detail.
                        </p>

                        <div class="gc-notice-actions">

                            <button type="button"
                                    class="gc-text-button"
                                    onclick="gcOpenDialog('gcHelpDialog')">
                                Learn more
                            </button>

                            <button type="button"
                                    class="gc-text-button"
                                    onclick="gcOpenDialog('gcSettingsDialog')">
                                View settings
                            </button>

                        </div>

                    </div>

                
</c:if>

                <%-- STREAM FEED --%>

                <div id="gcStreamFeed" class="gc-stream-feed">

                    <%-- ANNOUNCEMENTS --%>

                    <c:forEach var="a" items="${announcements}">

                        <article class="gc-announcement-post">

                            <div class="gc-post-header">

                                <div class="gc-post-avatar">
                                    👤
                                </div>

                                <div class="gc-post-author">

                                    <strong>
                                        <c:out value="${a.authorName}"/>
                                    </strong>

                                    <small>
                                        <c:out value="${a.createdAt}"/>
                                    </small>

                                </div>

                                <c:if test="${isTeacher}">

                                    <details class="gc-post-menu">

                                        <summary>⋮</summary>

                                        <div class="gc-post-menu-content">

                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/classroom/announcement/delete"
                                                  onsubmit="return confirm('Delete this announcement?');">

                                                <input type="hidden"
                                                       name="announcementId"
                                                       value="${a.announcementId}">

                                                <input type="hidden"
                                                       name="classroomId"
                                                       value="${selectedClass.classroomId}">

                                                <button type="submit">
                                                    Delete
                                                </button>

                                            </form>

                                        </div>

                                    </details>

                                </c:if>

                            </div>

                            <div class="gc-post-content gc-ann-rendered">
    <c:choose>
        <c:when test="${not empty a.contentHtml}">
            <c:out value="${a.contentHtml}" escapeXml="false"/>
        </c:when>
        <c:otherwise><c:out value="${a.content}"/></c:otherwise>
    </c:choose>
</div>
<c:if test="${not empty a.linkUrl and (fn:startsWith(fn:toLowerCase(a.linkUrl), 'https://') or fn:startsWith(fn:toLowerCase(a.linkUrl), 'http://'))}">
    <div class="gc-announcement-link"><a href="<c:out value='${a.linkUrl}'/>" target="_blank" rel="noopener noreferrer">&#128279; <c:out value="${a.linkUrl}"/></a></div>
</c:if>
<c:if test="${isTeacher}">
    <small class="gc-muted"><c:choose><c:when test="${a.allStudents}">Posted to all students</c:when><c:otherwise>Posted to selected students</c:otherwise></c:choose></small>
</c:if>

                            <%-- COMMENTS --%>

                            <div class="gc-comments">

                                <c:forEach var="cm"
                                           items="${announcementComments[a.announcementId]}">

                                    <div class="gc-comment-row">

                                        <div class="gc-comment-avatar">
                                            👤
                                        </div>

                                        <div class="gc-comment-body">

                                            <strong>
                                                <c:out value="${cm.authorName}"/>
                                            </strong>

                                            <p>
                                                <c:out value="${cm.content}"/>
                                            </p>

                                            <c:if test="${isTeacher || cm.authorId == sessionScope.loggedInUser.userId}">

                                                <form method="post"
                                                      action="${pageContext.request.contextPath}/classroom/announcement/comment/delete">

                                                    <input type="hidden"
                                                           name="commentId"
                                                           value="${cm.commentId}">

                                                    <input type="hidden"
                                                           name="classroomId"
                                                           value="${selectedClass.classroomId}">

                                                    <button type="submit"
                                                            class="gc-danger-btn">
                                                        Delete
                                                    </button>

                                                </form>

                                            </c:if>

                                        </div>

                                    </div>

                                </c:forEach>

                                <form method="post"
                                      class="gc-comment-form"
                                      action="${pageContext.request.contextPath}/classroom/announcement/comment">

                                    <input type="hidden"
                                           name="announcementId"
                                           value="${a.announcementId}">

                                    <input type="hidden"
                                           name="classroomId"
                                           value="${selectedClass.classroomId}">

                                    <input type="text"
                                           name="content"
                                           maxlength="2000"
                                           placeholder="Add class comment..."
                                           required>

                                    <button type="submit"
                                            title="Send comment">
                                        ➤
                                    </button>

                                </form>

                            </div>

                        </article>

                    </c:forEach>

                    <%-- ASSIGNMENT POSTS --%>

                    <c:forEach var="as" items="${assignments}">
                        <c:if test="${as.published}">

                        <article class="gc-feed-item gc-classwork-post">

                            <div class="gc-post-icon gc-assignment-icon">
                                📋
                            </div>

                            <a class="gc-feed-body"
                               href="${pageContext.request.contextPath}/classroom/classwork?id=${as.assignmentId}&amp;view=instructions">

                                <strong>
                                    <c:out value="${as.teacherName}"/> posted a new assignment:
                                    <c:out value="${as.title}"/>
                                </strong>

                                <small>
                                    <c:if test="${not empty as.dueDate}">
                                        Due:
                                        <c:out value="${as.dueDate}"/>
                                    </c:if>
                                </small>

                                <div class="gc-expanded-content" hidden>
                                    <c:out value="${as.description}"/>
                                </div>

                            </a>

                            <c:if test="${isTeacher}">

                                <details class="gc-post-menu">

                                    <summary>⋮</summary>

                                    <div class="gc-post-menu-content">

                                        <form method="post"
                                              action="${pageContext.request.contextPath}/classroom/assignment/delete"
                                              onsubmit="return confirm('Delete this assignment?');">

                                            <input type="hidden"
                                                   name="assignmentId"
                                                   value="${as.assignmentId}">

                                            <input type="hidden"
                                                   name="classroomId"
                                                   value="${selectedClass.classroomId}">

                                            <button type="submit">
                                                Delete
                                            </button>

                                        </form>

                                    </div>

                                </details>

                            </c:if>

                        </article>

                    </c:if>
                    </c:forEach>

                    <%-- MATERIAL POSTS --%>

                    <c:forEach var="m" items="${materials}">

                        <c:if test="${m.published}">

                            <article class="gc-feed-item gc-classwork-post">

                                <div class="gc-post-icon gc-material-icon">
                                    📖
                                </div>

                                <a class="gc-feed-body"
                                   href="${classUrl}&amp;tab=classwork&amp;materialId=${m.materialId}">

                                    <strong>
                                        New material:
                                        <c:out value="${m.title}"/>
                                    </strong>

                                    <small>
                                        Class material
                                    </small>

                                    <div class="gc-expanded-content" hidden>
                                        <c:out value="${m.description}"/>
                                    </div>

                                </a>

                            </article>

                        </c:if>

                    </c:forEach>

                    <%-- EMPTY STREAM --%>

                    <c:if test="${empty announcements and empty assignments and empty materials}">

                        <div class="gc-empty-stream">


                            <div class="gc-post-icon">
                                📢
                            </div>

                            <div>

                                <h3>Welcome to your classroom</h3>

                                <p>
                                    Announcements, assignments and
                                    materials will appear here.
                                </p>

                            </div>

                        </div>

                    </c:if>

                </div>

            </main>

        </div>

    </div>

    <%-- CLASS INFORMATION DIALOG --%>

    <dialog id="gcInfoDialog" class="gc-dialog">

        <h2>Class information</h2>

        <p>
            <b>Class name:</b>
            <c:out value="${selectedClass.className}"/>
        </p>

        <p>
            <b>Section:</b>
            <c:out value="${selectedClass.section}"/>
        </p>

        <p>
            <b>Subject:</b>
            <c:out value="${selectedClass.subject}"/>
        </p>

        <p>
            <b>Room:</b>
            <c:out value="${selectedClass.room}"/>
        </p>

        <div class="gc-dialog-actions">

            <button type="button"
                    class="gc-text-button"
                    onclick="gcCloseDialog('gcInfoDialog')">
                Close
            </button>

        </div>

    </dialog>

    <c:if test="${isTeacher}">

        <%-- DISPLAY CLASS CODE DIALOG --%>

        <dialog id="gcCodeDialog" class="gc-dialog gc-code-dialog">

            <h2>Class code</h2>

            <div class="gc-large-code">
                <c:out value="${selectedClass.classCode}"/>
            </div>

            <p>Share this code with your students.</p>

            <div class="gc-dialog-actions">

                <button type="button"
                        class="gc-text-button"
                        onclick="gcCloseDialog('gcCodeDialog')">
                    Close
                </button>

                <button type="button"
                        class="gc-primary-btn"
                        onclick="gcStreamCopyCode()">
                    Copy
                </button>

            </div>

        </dialog>

        <%-- REPOST DIALOG --%>

        <jsp:include page="repost-modal.jsp"/>

        <%-- CLASS SETTINGS DIALOG --%>

        <dialog id="gcSettingsDialog" class="gc-dialog">

            <h2>Class settings</h2>

            <form method="post"
                  action="${pageContext.request.contextPath}/classroom/update">

                <input type="hidden"
                       name="classroomId"
                       value="${selectedClass.classroomId}">

                <label>Class name (required)</label>

                <input class="gc-input"
                       type="text"
                       name="className"
                       maxlength="100"
                       value="<c:out value='${selectedClass.className}'/>"
                       required>

                <label>Section</label>

                <input class="gc-input"
                       type="text"
                       name="section"
                       maxlength="50"
                       value="<c:out value='${selectedClass.section}'/>">

                <label>Subject</label>

                <input class="gc-input"
                       type="text"
                       name="subject"
                       maxlength="100"
                       value="<c:out value='${selectedClass.subject}'/>">

                <label>Room</label>

                <input class="gc-input"
                       type="text"
                       name="room"
                       maxlength="50"
                       value="<c:out value='${selectedClass.room}'/>">

                <div class="gc-dialog-actions">

                    <button type="submit"
                            class="gc-primary-btn">
                        Save class details
                    </button>

                </div>

            </form>

            <hr>

            <h3>Classwork on the stream</h3>

            <select id="gcStreamPreference"
                    class="gc-input"
                    onchange="gcSaveStreamPreference()">

                <option value="condensed">
                    Show condensed notifications
                </option>

                <option value="expanded">
                    Show attachments and details
                </option>

                <option value="hidden">
                    Hide classwork notifications
                </option>

            </select>

            <small>
                Stream display preferences apply to this browser.
            </small>

            <div class="gc-dialog-actions">

                <button type="button"
                        class="gc-text-button"
                        onclick="gcCloseDialog('gcSettingsDialog')">
                    Close
                </button>

            </div>

        </dialog>

        <%-- LEARN MORE DIALOG --%>

        <dialog id="gcHelpDialog" class="gc-dialog">

            <h2>About your stream</h2>

            <p>
                The stream displays announcements,
                assignments and published materials.
            </p>

            <p>
                You can choose condensed, expanded or hidden
                classwork notifications in Class settings.
            </p>

            <div class="gc-dialog-actions">

                <button type="button"
                        class="gc-text-button"
                        onclick="gcCloseDialog('gcHelpDialog')">
                    Close
                </button>

            </div>

        </dialog>

    </c:if>

    <input type="hidden"
           id="gcStreamClassId"
           value="${selectedClass.classroomId}">

</c:when>



        <%-- CLASSWORK PAGE --%>
        <c:when test="${activeTab == 'classwork'}">
            <jsp:include page="classwork-tab.jsp"/>
        </c:when>
        <%-- CREATE MATERIAL PAGE --%>
        <c:when test="${activeTab == 'material' and isTeacher}">
          <c:choose>
            <c:when test="${selectedClass.archived}"><div class="gc-info-card">Restore this classroom before creating materials.</div></c:when>
            <c:otherwise>
            <style>
                #gcMaterialForm .mat-actions{display:flex;align-items:center;gap:10px;margin-left:auto;flex-wrap:wrap}
                #gcMaterialForm .mat-students{max-height:210px;overflow-y:auto;overscroll-behavior:contain;padding:5px 2px}
                #gcMaterialForm .mat-person{display:flex;gap:10px;align-items:center;padding:9px 4px;margin:0;cursor:pointer;overflow-wrap:anywhere}
                #gcMaterialForm .mat-person input{width:16px;height:16px;flex:none}
                #gcMaterialForm .mat-attach{border:1px solid #dadce0;background:#fff;color:#0b57d0;border-radius:24px;padding:11px 16px;cursor:pointer;font:inherit}
                #gcMaterialForm .mat-attach:hover{background:#e8f0fe}
                #gcMaterialForm .mat-files{list-style:none;padding:0;margin:12px 0}
                #gcMaterialForm .mat-files li{display:flex;align-items:center;gap:10px;border:1px solid #dadce0;border-radius:8px;padding:10px;margin:6px 0;overflow-wrap:anywhere}
                #gcMaterialForm .mat-files li span{flex:1;min-width:0}
                #gcMaterialForm .mat-files button{border:0;background:none;cursor:pointer;color:#5f6368;font-size:20px}
                #gcMaterialForm .mat-error{color:#b3261e;font-size:13px;margin:10px 0}
                #gcMaterialForm .mat-settings select{width:100%}
                #gcMaterialForm .mat-recipient-summary{font-size:13px;color:#5f6368;margin:8px 0}
                @media(max-width:850px){#gcMaterialForm .gc-material-layout{display:block}#gcMaterialForm .mat-settings{margin-top:12px}}
            </style>
            <form id="gcMaterialForm" method="post" action="${pageContext.request.contextPath}/material/create" enctype="multipart/form-data">
                <div class="gc-material-header" style="flex-wrap:wrap;">
                    <a href="${classUrl}&amp;tab=classwork" class="gc-material-close" aria-label="Back to Classwork">×</a>
                    <h2>Material</h2>
                    <div class="mat-actions">
                        <a href="${classUrl}&amp;tab=classwork" class="gc-text-button">Cancel</a>
                        <button type="submit" name="published" value="false" class="gc-text-button">Save draft</button>
                        <button type="submit" name="published" value="true" class="gc-primary-btn">Post</button>
                    </div>
                </div>
                <c:if test="${param.error == 'invalidMaterial'}"><div class="mat-error" role="alert">Could not save material. Check title, link, recipients and file limits.</div></c:if>
                <div class="gc-material-layout">
                    <div class="gc-material-main">
                        <div class="gc-info-card">
                            <label for="materialTitle">Title (required)</label>
                            <input type="text" id="materialTitle" name="title" class="gc-input" placeholder="Title" maxlength="200" required>
                            <label for="materialDescription">Description (optional)</label>
                            <textarea id="materialDescription" name="description" class="gc-textarea" placeholder="Description" maxlength="5000"></textarea>
                        </div>
                        <div class="gc-info-card">
                            <h3>Attachments</h3>
                            <p class="gc-muted">Upload PDF, Word, PowerPoint, Excel, images, text or ZIP (up to 25 MB each, 100 MB total), or add a link.</p>
                            <div style="display:flex;gap:12px;flex-wrap:wrap;">
                                <button type="button" id="matUpload" class="mat-attach">⬆ Upload files</button>
                                <button type="button" id="matLink" class="mat-attach">🔗 Link</button>
                            </div>
                            <input type="file" id="materialFile" name="attachmentFiles" multiple hidden accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.txt,.jpg,.jpeg,.png,.gif,.webp,.zip">
                            <ul id="matFileList" class="mat-files"></ul>
                            <div id="matLinkBox" hidden>
                                <label for="materialFileUrl">Attachment link (optional)</label>
                                <div style="display:flex;gap:8px;align-items:center;">
                                    <input type="url" id="materialFileUrl" name="fileUrl" class="gc-input" placeholder="https://example.com" maxlength="500" style="flex:1;min-width:0;">
                                    <button type="button" id="matRemoveLink" class="gc-text-button">Remove</button>
                                </div>
                            </div>
                            <div id="matError" class="mat-error" role="alert"></div>
                        </div>
                    </div>
                    <div class="gc-material-settings mat-settings">
                        <div class="gc-info-card">
                            <h3>For</h3>
                            <label for="matClass">Classroom</label>
                            <select id="matClass" name="classroomId" class="gc-input" required>
                                <c:forEach var="cls" items="${teachingClasses}">
                                    <option value="${cls.classroomId}" <c:if test="${cls.classroomId == selectedClass.classroomId}">selected</c:if>><c:out value="${cls.className}"/> <c:if test="${not empty cls.section}">— <c:out value="${cls.section}"/></c:if></option>
                                </c:forEach>
                            </select>
                            <label for="matAudience">Students</label>
                            <select id="matAudience" name="allStudents" class="gc-input">
                                <option value="true">All students</option>
                                <option value="false">Selected students</option>
                            </select>
                            <div id="matRecipientBox" hidden>
                                <label class="mat-person"><input id="matSelectAll" type="checkbox"> Select all</label>
                                <div class="mat-students">
                                  <c:forEach var="cls" items="${teachingClasses}">
                                    <div class="mat-class-students" data-class="${cls.classroomId}" hidden>
                                      <c:if test="${empty announcementStudents[cls.classroomId]}"><p class="gc-muted">No enrolled students.</p></c:if>
                                      <c:forEach var="st" items="${announcementStudents[cls.classroomId]}">
                                        <label class="mat-person"><input type="checkbox" name="studentIds" value="${st.userId}" disabled><span><c:out value="${st.fullName}"/></span></label>
                                      </c:forEach>
                                    </div>
                                  </c:forEach>
                                </div>
                                <p id="matSelectedCount" class="mat-recipient-summary" aria-live="polite"></p>
                            </div>
                            <label for="matTopic">Topic</label>
                            <select id="matTopic" name="topic" class="gc-input"><option value="">No topic</option></select>
                            <button type="button" class="gc-text-button" id="matNewTopic">+ Create topic</button>
                            <div id="matTopicEditor" hidden>
                                <input id="matNewTopicName" class="gc-input" type="text" maxlength="120" placeholder="Topic name">
                                <button type="button" class="gc-primary-btn" id="matAddTopic">Add</button>
                                <button type="button" class="gc-text-button" id="matCancelTopic">Cancel</button>
                                <p id="matTopicError" class="mat-error" role="alert"></p>
                            </div>
                            <div hidden id="matTopicData">
                              <c:forEach var="cls" items="${teachingClasses}">
                                <select data-class="${cls.classroomId}" disabled>
                                  <c:forEach var="t" items="${materialTopics[cls.classroomId]}">
                                    <option value="<c:out value='${t.topicName}'/>"><c:out value="${t.topicName}"/></option>
                                  </c:forEach>
                                </select>
                              </c:forEach>
                            </div>
                            <p class="gc-muted">Only selected students can see published material.</p>
                        </div>
                    </div>
                </div>
            </form>
            <script>
            (function(){
                const form = document.getElementById('gcMaterialForm');
                const cls = document.getElementById('matClass');
                const audience = document.getElementById('matAudience');
                const box = document.getElementById('matRecipientBox');
                const all = document.getElementById('matSelectAll');
                const topic = document.getElementById('matTopic');
                const topicEditor=document.getElementById('matTopicEditor'), topicName=document.getElementById('matNewTopicName'), topicError=document.getElementById('matTopicError'), addTopic=document.getElementById('matAddTopic');
                document.getElementById('matNewTopic').onclick=()=>{topicEditor.hidden=false;topicName.focus();};
                document.getElementById('matCancelTopic').onclick=()=>{topicEditor.hidden=true;topicName.value='';topicError.textContent='';};
                addTopic.onclick=async()=>{
                    const name=topicName.value.trim(), id=cls.value;
                    if(!name){topicError.textContent='Enter topic name.';return;}
                    addTopic.disabled=true;cls.disabled=true;topicError.textContent='';
                    try{
                        const response=await fetch('${pageContext.request.contextPath}/classroom/topic/api/create',{method:'POST',credentials:'same-origin',headers:{'Content-Type':'application/x-www-form-urlencoded','Accept':'application/json'},body:new URLSearchParams({classroomId:id,topicName:name})});
                        const data=await response.json();if(!response.ok||!data.success)throw new Error(data.message||'Could not create topic.');
                        const source=Array.from(document.querySelectorAll('#matTopicData select')).find(s=>s.dataset.class===id);
                        if(source&&!Array.from(source.options).some(o=>o.value===data.topicName))source.add(new Option(data.topicName,data.topicName));
                        if(!Array.from(topic.options).some(o=>o.value===data.topicName))topic.add(new Option(data.topicName,data.topicName));
                        topic.value=data.topicName;topicEditor.hidden=true;topicName.value='';
                    }catch(e){topicError.textContent=e.message||'Could not create topic.';}
                    finally{addTopic.disabled=false;cls.disabled=false;}
                };
                topicName.addEventListener('keydown',e=>{if(e.key==='Enter'){e.preventDefault();addTopic.click();}});
                const groups = Array.from(form.querySelectorAll('.mat-class-students'));
                const input = document.getElementById('materialFile');
                const link = document.getElementById('materialFileUrl');
                const error = document.getElementById('matError');
                let files = [];
                function activeChecks(){return Array.from(form.querySelectorAll('.mat-class-students input:not(:disabled)'));}
                function count(){const list=activeChecks(), n=list.filter(c=>c.checked).length;all.checked=list.length>0&&n===list.length;all.indeterminate=n>0&&n<list.length;document.getElementById('matSelectedCount').textContent=n+' / '+list.length+' selected';}
                function updateAudience(){box.hidden=audience.value==='true';groups.forEach(g=>{const active=g.dataset.class===cls.value;g.hidden=!active;g.querySelectorAll('input').forEach(c=>{c.disabled=!active||box.hidden;});});count();}
                function updateClass(){topicEditor.hidden=true;topicName.value='';topicError.textContent='';groups.forEach(g=>g.querySelectorAll('input').forEach(c=>{c.checked=false;}));topic.replaceChildren(new Option('No topic',''));const source=Array.from(document.querySelectorAll('#matTopicData select')).find(s=>s.dataset.class===cls.value);if(source)Array.from(source.options).forEach(o=>topic.add(new Option(o.text,o.value)));updateAudience();}
                cls.addEventListener('change',updateClass);audience.addEventListener('change',updateAudience);box.addEventListener('change',e=>{if(e.target===all)activeChecks().forEach(c=>c.checked=all.checked);count();});
                function renderFiles(){const dt=new DataTransfer();files.forEach(f=>dt.items.add(f));input.files=dt.files;const list=document.getElementById('matFileList');list.replaceChildren();files.forEach((f,i)=>{const li=document.createElement('li'), name=document.createElement('span'), remove=document.createElement('button');name.textContent=f.name+' ('+Math.ceil(f.size/1024)+' KB)';remove.type='button';remove.textContent='×';remove.setAttribute('aria-label','Remove '+f.name);remove.onclick=()=>{files.splice(i,1);renderFiles();};li.append(name,remove);list.append(li);});}
                document.getElementById('matUpload').addEventListener('click',()=>input.click());
                input.addEventListener('change',()=>{error.textContent='';for(const f of Array.from(input.files)){if(f.size>25*1024*1024){error.textContent='Each file must be at most 25 MB.';continue;}if(!/\.(pdf|docx?|pptx?|xlsx?|txt|jpe?g|png|gif|webp|zip)$/i.test(f.name)){error.textContent='Unsupported file type: '+f.name;continue;}if(!files.some(x=>x.name===f.name&&x.size===f.size&&x.lastModified===f.lastModified)){if(files.reduce((n,x)=>n+x.size,0)+f.size>100*1024*1024){error.textContent='Combined files must be at most 100 MB.';continue;}files.push(f);}}renderFiles();});
                document.getElementById('matLink').addEventListener('click',()=>{document.getElementById('matLinkBox').hidden=false;link.focus();});
                document.getElementById('matRemoveLink').addEventListener('click',()=>{link.value='';document.getElementById('matLinkBox').hidden=true;});
                form.addEventListener('submit',e=>{error.textContent='';if(!topicEditor.hidden){e.preventDefault();topicError.textContent='Add or cancel the new topic first.';}else if(!document.getElementById('materialTitle').value.trim()){e.preventDefault();error.textContent='Title is required.';}else if(audience.value==='false'&&!activeChecks().some(c=>c.checked)){e.preventDefault();error.textContent='Select at least one student.';}else if(link.value&&!/^https?:\/\//i.test(link.value)){e.preventDefault();error.textContent='Use an http or https link.';}});
                updateClass();
            })();
            </script>
            </c:otherwise>
          </c:choose>
        </c:when>

<%-- PEOPLE PAGE --%>

<c:when test="${activeTab == 'people'}">

    <style>
        .gc-people-heading {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 16px 0;
            border-bottom: 1px solid #0b57d0;
            margin-bottom: 16px;
            color: #0b57d0;
        }

        .gc-people-heading h2 {
            margin: 0;
            font-size: 28px;
            font-weight: 400;
        }

        .gc-people-actions {
            display: flex;
            align-items: center;
            gap: 18px;
        }

        .gc-invite-icon {
            border: none;
            background: transparent;
            color: #0b57d0;
            width: 42px;
            height: 42px;
            border-radius: 50%;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .gc-invite-icon:hover {
            background: #e8f0fe;
        }

        .gc-member-row {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 16px;
            border-bottom: 1px solid #dadce0;
        }

        .gc-member-info {
            flex: 1;
            min-width: 0;
            overflow-wrap: anywhere;
        }

        .gc-pending-avatar {
            background: #e0e0e0 !important;
            color: #757575 !important;
        }

        .gc-invited-label {
            color: #80868b;
            font-size: 13px;
            margin-left: 6px;
        }

        .gc-cancel-invite {
            background: transparent;
            border: none;
            color: #c5221f;
            cursor: pointer;
            padding: 8px 12px;
            border-radius: 5px;
        }

        .gc-cancel-invite:hover {
            background: #fce8e6;
        }

        .gc-member-toolbar {
            display: flex;
            align-items: center;
            gap: 18px;
            padding: 12px 16px;
            border-bottom: 1px solid #dadce0;
        }

        .gc-member-checkbox {
            width: 18px;
            height: 18px;
            cursor: pointer;
        }
    </style>

    <div class="gc-people">

        <%-- TEACHERS SECTION --%>

        <div class="gc-people-heading">
            <h2>Teachers</h2>
        </div>

        <div class="gc-info-card"
             style="margin-bottom:30px;padding:0;">

            <div class="gc-member-row">

                <div class="gc-person-avatar">
                    <c:choose>
                        <c:when test="${not empty selectedClass.teacher.fullName}">
                            <c:out value="${selectedClass.teacher.fullName.substring(0,1).toUpperCase()}"/>
                        </c:when>
                        <c:otherwise>T</c:otherwise>
                    </c:choose>
                </div>

                <div class="gc-member-info">

                    <strong>
                        <c:out value="${selectedClass.teacher.fullName}"/>
                    </strong>

                    <div class="gc-muted"
                         style="font-size:12px;">
                        Teacher
                    </div>

                </div>

            </div>

        </div>


        <%-- STUDENTS HEADER --%>

        <div class="gc-people-heading">

            <h2>Students</h2>

            <div class="gc-people-actions">

                <span style="font-size:14px;">
                    <c:out value="${fn:length(students)}"/>
                    students
                </span>

                <%-- INVITE STUDENT BUTTON --%>

                <c:if test="${isTeacher and not selectedClass.archived}">

                    <button type="button"
                            class="gc-invite-icon"
                            title="Invite students"
                            aria-label="Invite students"
                            onclick="gcOpenStudentInvitation()">

                        <svg xmlns="http://www.
                        
                        w3.org/2000/svg"
                             width="24"
                             height="24"
                             viewBox="0 0 24 24"
                             fill="currentColor">

                            <path d="M15 12c2.21 0 4-1.79
                                     4-4s-1.79-4-4-4-4
                                     1.79-4 4 1.79 4 4 4z
                                     M15 14c-2.67 0-8
                                     1.34-8 4v2h16v-2c0-2.66
                                     -5.33-4-8-4z
                                     M5 10V7H3v3H0v2h3v3h2v-3h3v-2z"/>

                        </svg>

                    </button>

                </c:if>

            </div>

        </div>


        <%-- ENROLLED STUDENTS --%>

        <c:choose>

            <c:when test="${not empty students}">

                <c:choose>

                    <%-- TEACHER VIEW --%>

                    <c:when test="${isTeacher and not selectedClass.archived}">

                        <form method="post"
                              id="gcRemoveStudentsForm"
                              action="${pageContext.request.contextPath}/classroom/remove-members"
                              onsubmit="return gcConfirmRemoveStudents();">

                            <input type="hidden"
                                   name="classroomId"
                                   value="${selectedClass.classroomId}"/>

                            <div class="gc-member-toolbar">

                                <input type="checkbox"
                                       id="gcSelectAllStudents"
                                       class="gc-member-checkbox"
                                       aria-label="Select all students"
                                       onchange="gcSelectAllMembers(this)"/>

                                <button type="submit"
                                        class="gc-text-button"
                                        style="color:#c5221f;">
                                    Remove selected
                                </button>

                            </div>

                            <c:forEach var="st"
                                       items="${students}">

                                <div class="gc-member-row">

                                    <input type="checkbox"
                                           name="studentId"
                                           class="gc-member-checkbox gc-student-check"
                                           value="${st.userId}"/>

                                    <div class="gc-person-avatar">

                                        <c:choose>

                                            <c:when test="${not empty st.fullName}">
                                                <c:out value="${st.fullName.substring(0,1).toUpperCase()}"/>
                                            </c:when>

                                            <c:otherwise>?</c:otherwise>

                                        </c:choose>

                                    </div>

                                    <div class="gc-member-info">

                                        <strong>
                                            <c:out value="${st.fullName}"/>
                                        </strong>

                                        <div class="gc-muted"
                                             style="font-size:12px;">

                                            <c:out value="${st.email}"/>

                                        </div>

                                    </div>

                                </div>

                            </c:forEach>

                        </form>

                    </c:when>


                    <%-- STUDENT / READ-ONLY VIEW --%>

                    <c:otherwise>

                        <c:forEach var="st"
                                   items="${students}">

                            <div class="gc-member-row">

                                <div class="gc-person-avatar">

                                    <c:choose>

                                        <c:when test="${not empty st.fullName}">
                                            <c:out value="${st.fullName.substring(0,1).toUpperCase()}"/>
                                        </c:when>

                                        <c:otherwise>?</c:otherwise>

                                    </c:choose>

                                </div>

                                <div class="gc-member-info">

                                    <strong>
                                        <c:out value="${st.fullName}"/>
                                    </strong>

                                    <div class="gc-muted"
                                         style="font-size:12px;">
                                        <c:out value="${st.email}"/>
                                    </div>

                                </div>

                            </div>

                        </c:forEach>

                    </c:otherwise>

                </c:choose>

            </c:when>

            <c:otherwise>

                <c:if test="${not isTeacher or empty pendingInvitations}">

                    <div class="gc-info-card"
                         style="text-align:center;padding:30px;">

                        <p class="gc-muted">
                            No students enrolled yet.
                        </p>

                    </div>

                </c:if>

            </c:otherwise>

        </c:choose>


        <%-- PENDING INVITATIONS --%>

        <c:if test="${isTeacher}">

            <c:forEach var="inv"
                       items="${pendingInvitations}">

                <c:if test="${inv.status == 'PENDING'}">

                    <div class="gc-member-row">

                        <div class="gc-person-avatar gc-pending-avatar">

                            <svg xmlns="http://www.w3.org/2000/svg"
                                 width="22"
                                 height="22"
                                 viewBox="0 0 24 24"
                                 fill="currentColor">

                                <path d="M12 12c2.21 0 4-1.79
                                         4-4s-1.79-4-4-4-4
                                         1.79-4 4 1.79 4 4 4z
                                         M12 14c-2.67 0-8
                                         1.34-8 4v2h16v-2c0-2.66
                                         -5.33-4-8-4z"/>

                            </svg>

                        </div>

                        <div class="gc-member-info">

                            <strong style="color:#5f6368;">

                                <c:out value="${inv.invitedUserName}"/>

                            </strong>

                            <span class="gc-invited-label">
                                (invited)
                            </span>

                            <div class="gc-muted"
                                 style="font-size:12px;">

                                <c:out value="${inv.invitedUserEmail}"/>

                            </div>

                        </div>


                        <%-- CANCEL INVITATION --%>

                        <c:if test="${not selectedClass.archived}">

                            <form method="post"action="${pageContext.request.contextPath}/classroom/invitations/cancel"
                                  onsubmit="return confirm('Cancel this invitation?');">

                                <input type="hidden"
                                       name="invitationId"
                                       value="${inv.invitationId}"/>

                                <input type="hidden"
                                       name="classroomId"
                                       value="${selectedClass.classroomId}"/>

                                <button type="submit"
                                        class="gc-cancel-invite">

                                    Cancel invitation

                                </button>

                            </form>

                        </c:if>

                    </div>

                </c:if>

            </c:forEach>

        </c:if>


        <%-- INCLUDE INVITATION MODAL --%>

        <c:if test="${isTeacher and not selectedClass.archived}">

            <jsp:include page="invitation-modal.jsp"/>

        </c:if>

    </div>


    <script>

    function gcOpenStudentInvitation() {

        const classroomId = '${selectedClass.classroomId}';
        const classCode = '${selectedClass.classCode}';
        const codeEnabled = '${selectedClass.classCodeEnabled}' === 'true';

        let inviteLink = '';

        if (codeEnabled && classCode) {

            const url = new URL(
                '<c:url value="/classroom/dashboard"/>',
                window.location.origin
            );

            url.searchParams.set('classCode', classCode);

            inviteLink = url.href;
        }

        openStudentInviteModal(classroomId, inviteLink);
    }


        function gcSelectAllMembers(source) {

            document.querySelectorAll(
                '.gc-student-check'
            ).forEach(function (checkbox) {

                checkbox.checked = source.checked;

            });

        }


        function gcConfirmRemoveStudents() {

            const selected = document.querySelectorAll(
                '.gc-student-check:checked'
            );

            if (selected.length === 0) {

                alert('Please select at least one student.');

                return false;
            }

            return confirm(
                'Remove the selected student(s) from this class?'
            );
        }

    </script>

</c:when>


        <%-- GRADES PAGE --%>
        <c:when test="${activeTab == 'grades'}">
            <div class="gc-info-card">
                <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;">
                    <h2 style="margin:0;">Grades</h2>
                    <c:if test="${isTeacher and not empty gradebook}">
                        <span class="gc-muted">Class average:
                            <c:choose>
                                <c:when test="${gradebook.classAveragePercent != null}"><c:out value="${gradebook.classAveragePercent}"/>%</c:when>
                                <c:otherwise>—</c:otherwise>
                            </c:choose>
                        </span>
                    </c:if>
                </div>
                <p class="gc-muted" style="margin-top:8px;">
                    <c:choose>
                        <c:when test="${isTeacher}">Only graded points count. Ungraded work is excluded; overdue ungraded work counts as missing.</c:when>
                        <c:otherwise>You can only see your own grades.</c:otherwise>
                    </c:choose>
                </p>
                <c:choose>
                    <c:when test="${empty gradebook or empty gradebook.assignments}">
                        <p class="gc-muted">No graded assignments yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div style="overflow-x:auto;margin-top:14px;">
                            <table style="border-collapse:collapse;width:100%;min-width:520px;font-size:13px;">
                                <thead>
                                    <tr>
                                        <th style="text-align:left;padding:10px 8px;border-bottom:2px solid #dadce0;position:sticky;left:0;background:#fff;">Student</th>
                                        <c:forEach var="as" items="${gradebook.assignments}">
                                            <th style="text-align:left;padding:10px 8px;border-bottom:2px solid #dadce0;min-width:120px;vertical-align:bottom;">
                                                <a href="${pageContext.request.contextPath}/classroom/classwork?id=${as.assignmentId}" style="color:#0b57d0;text-decoration:none;font-weight:500;">
                                                    <c:out value="${as.title}"/>
                                                </a>
                                                <div class="gc-muted" style="font-weight:400;">
                                                    <c:choose>
                                                        <c:when test="${as.maxPoints != null}"><c:out value="${as.maxPoints}"/> pts</c:when>
                                                        <c:otherwise>Ungraded</c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </th>
                                        </c:forEach>
                                        <th style="text-align:left;padding:10px 8px;border-bottom:2px solid #dadce0;min-width:130px;vertical-align:bottom;">Total</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="row" items="${gradebook.rows}">
                                        <tr>
                                            <td style="padding:10px 8px;border-bottom:1px solid #e0e0e0;position:sticky;left:0;background:#fff;font-weight:500;">
                                                <c:out value="${row.studentName}"/>
                                                <c:if test="${row.missingCount > 0}">
                                                    <div class="gc-muted" style="font-weight:400;color:#c5221f;"><c:out value="${row.missingCount}"/> missing</div>
                                                </c:if>
                                            </td>
                                            <c:forEach var="as" items="${gradebook.assignments}">
                                                <c:set var="cell" value="${row.cells[as.assignmentId]}"/>
                                                <td style="padding:10px 8px;border-bottom:1px solid #e0e0e0;">
                                                    <c:choose>
                                                        <c:when test="${not empty cell and cell.grade != null}">
                                                            <span style="color:#137333;font-weight:500;"><c:out value="${cell.grade}"/></span><c:if test="${as.maxPoints != null}"> / <c:out value="${as.maxPoints}"/></c:if>
                                                        </c:when>
                                                        <c:when test="${not empty cell and cell.turnedIn}">
                                                            <span class="gc-muted">Turned in</span>
                                                        </c:when>
                                                        <c:when test="${not empty cell}">
                                                            <span class="gc-muted"><c:out value="${cell.status}"/></span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="gc-muted">—</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </c:forEach>
                                            <td style="padding:10px 8px;border-bottom:1px solid #e0e0e0;">
                                                <c:choose>
                                                    <c:when test="${row.percent != null}">
                                                        <strong><c:out value="${row.earnedPoints}"/> / <c:out value="${row.possiblePoints}"/></strong>
                                                        <span class="gc-muted">(<c:out value="${row.percent}"/>%)</span>
                                                    </c:when>
                                                    <c:otherwise><span class="gc-muted">—</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </c:when>
        <%-- FALLBACK --%>
        <c:otherwise>
            <div class="gc-banner">
                <div class="gc-banner-content">
                    <h1>
                        <c:out value="${selectedClass.className}"/>
                    </h1>
                    <p>
                        <c:out value="${selectedClass.section}"/>
                    </p>
                </div>
                <div class="gc-banner-art">
                    📚
                </div>
            </div>
            <div class="gc-stream-grid">
                <div class="gc-stream-left">
                    <c:if test="${isTeacher}">
                        <div class="gc-info-card">
                            <h3>Class code</h3>
                            <div class="gc-class-code">
                                <c:out value="${selectedClass.classCode}"/>
                            </div>
                            <button type="button"
                                    class="gc-text-button"
                                    onclick="gcCopyCode()">
                                Copy class code
                            </button>
                            <input type="hidden"
                                   id="gcCode"
                                   value="<c:out value='${selectedClass.classCode}'/>">
                            <small id="gcCopyStatus"></small>
                        </div>
                    </c:if>
                    <div class="gc-info-card">
                        <h3>Upcoming</h3>
                        <p>No work due soon.</p>
                        <a href="${classUrl}&tab=classwork" class="gc-text-button">
                            View all
                        </a>
                    </div>
                </div>
                <div class="gc-stream-right">
                    <c:if test="${isTeacher}">
                        <div class="gc-announcement-actions">
                            <button type="button"
                                    class="gc-announcement-btn"
                                    onclick="gcToggleAnnouncement()">
                                ✎ New announcement
                            </button>
                        </div>
                        <div id="gcAnnouncementBox"
                             class="gc-info-card"
                             style="display:none;">
                            <textarea class="gc-textarea" placeholder="Announce something to your class"></textarea>
                            <p class="gc-muted">Announcement posting is not connected yet.</p>
                            <div class="gc-form-actions">
                                <button type="button" class="gc-text-button" onclick="gcToggleAnnouncement()">Cancel</button>
                                <button type="button" class="gc-primary-btn" disabled>Post</button>
                            </div>
                        </div>
                    </c:if>
                    <div class="gc-empty-stream">
                        <span class="gc-post-icon">📢</span>
                        <div>
                            <h3>Welcome to your classroom</h3>
                            <p>Classroom announcements and recent posts will appear here.</p>
                        </div>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<c:if test="${isTeacher and activeTab == 'stream'}">
    <jsp:include page="announcement-modal.jsp"/>
</c:if>
<script>
    function gcToggleCreateMenu() {
        const menu = document.getElementById('gcCreateMenu');
        if (menu) {
            menu.style.display =
                menu.style.display === 'block'
                    ? 'none' : 'block';
        }
    }
    function gcToggleAnnouncement() {
        const box =
            document.getElementById('gcAnnouncementBox');
        if (box) {
            box.style.display =
                box.style.display === 'none'
                    ? 'block' : 'none';
        }
    }
    async function gcCopyCode() {
        const code =
            document.getElementById('gcCode').value;
        const status =
            document.getElementById('gcCopyStatus');
        try {
            await navigator.clipboard.writeText(code);
            status.textContent = 'Copied!';
        } catch (error) {
            status.textContent =
                'Please copy the class code manually.';
        }
    }
    function gcShowFiles(input) {
        const el = document.getElementById('gcFileName');
        if (!input.files || input.files.length === 0) {
            el.textContent = '';
            return;
        }
        if (input.files.length === 1) {
            el.textContent = input.files[0].name;
        } else {
            el.textContent = input.files.length + ' files selected';
        }
    }
    function gcToggleLink() {
        const box = document.getElementById('gcLinkBox');
        box.style.display =
            box.style.display === 'none' ? 'block' : 'none';
    }
    document.addEventListener('click', function(event) {
        const dropdown =
            document.querySelector('.gc-create-dropdown');
        const menu =
            document.getElementById('gcCreateMenu');
        if (dropdown && menu &&
            !dropdown.contains(event.target)) {
            menu.style.display = 'none';
        }
    });
    
    
    

function gcOpenDialog(id){ const d=document.getElementById(id); if(d && !d.open)d.showModal(); }
function gcCloseDialog(id){ const d=document.getElementById(id); if(d && d.open)d.close(); }
function gcToggleCodeMenu(e){ if(e)e.stopPropagation(); const m=document.getElementById('gcCodeMenu'); if(m)m.style.display=m.style.display==='block'?'none':'block'; }
document.addEventListener('click',function(e){const m=document.getElementById('gcCodeMenu'); if(m && !e.target.closest('.gc-code-dropdown'))m.style.display='none';});
async function gcCopyText(text){const status=document.getElementById('gcCodeStatus'); try{await navigator.clipboard.writeText(text); if(status)status.textContent='Copied!';}catch(e){window.prompt('Copy this text:',text);}}
function gcCopyClassCode(){const c=document.getElementById('gcCurrentCode'); if(c)gcCopyText(c.textContent.trim());}
function gcStreamCopyCode(){gcCopyClassCode();}
function gcCopyInviteLink(){const c=document.getElementById('gcCurrentCode'); if(!c)return; const u=new URL('<c:url value="/classroom/invite"/>',location.origin); u.searchParams.set('classCode',c.textContent.trim()); gcCopyText(u.href);}
function gcDismissNotice(){const n=document.getElementById('gcStreamNotice');if(n)n.hidden=true;}
function gcSaveStreamPreference(){const p=document.getElementById('gcStreamPreference');if(!p)return;try{localStorage.setItem('gc-stream-'+document.getElementById('gcStreamClassId').value,p.value);}catch(e){}gcApplyStreamPreference(p.value);}
function gcApplyStreamPreference(v){document.querySelectorAll('.gc-classwork-post').forEach(e=>{e.hidden=v==='hidden';const x=e.querySelector('.gc-expanded-content');if(x)x.hidden=v!=='expanded';});}
(function(){const p=document.getElementById('gcStreamPreference');if(p){try{p.value=localStorage.getItem('gc-stream-'+document.getElementById('gcStreamClassId').value)||'condensed';}catch(e){}gcApplyStreamPreference(p.value);}let count=0;document.querySelectorAll('.gc-upcoming-item').forEach(e=>{const d=new Date(e.dataset.due.replace(' ','T'));if(d>=new Date()){e.hidden=false;count++;}});const n=document.getElementById('gcNoUpcoming');if(n)n.hidden=count>0;})();
</script>



<style>
.gc-ann-rendered ul{list-style:disc;padding-left:24px}.gc-ann-rendered{overflow-wrap:anywhere}.gc-classroom [hidden]{display:none!important}.gc-announcement-link{margin:12px 0;padding:12px;border:1px solid #dadce0;border-radius:8px;overflow-wrap:anywhere}.gc-announcement-link a{color:#0b57d0}.gc-announcement-dialog{width:min(900px,92vw);max-height:90vh;border:0;border-radius:12px;padding:0}.gc-announcement-dialog::backdrop{background:#0008}.gc-modal-header{padding:24px;border-bottom:1px solid #ddd;font-size:24px}.gc-modal-body{padding:24px}.gc-recipient-row,.gc-modal-footer,.gc-modal-actions{display:flex;gap:16px;align-items:center}.gc-modal-footer{justify-content:space-between;margin-top:20px}.gc-editor{background:#f5f6f7;padding:16px;margin-top:20px}.gc-editor textarea{display:block;width:100%;min-height:150px;border:0;background:transparent;resize:vertical}.gc-link-box input{width:100%;padding:10px}.gc-post-btn{border:0;border-radius:24px;padding:12px 28px;background:#0b57d0;color:white}.gc-post-btn:disabled{background:#ddd;color:#777}.gc-code-dropdown{position:relative}.gc-code-menu{display:none;position:absolute;right:0;z-index:20;background:#fff;min-width:180px;box-shadow:0 3px 12px #0003}.gc-code-menu button{display:block;width:100%;text-align:left;border:0;background:transparent;padding:12px;cursor:pointer}


</style>
<script>
(function () {
    const base = '${pageContext.request.contextPath}/classroom/topic';
    const classroomId = '${selectedClass.classroomId}';
    const pickers = Array.from(document.querySelectorAll('.gc-topic-picker'));
    pickers.forEach(select => {
        let previous = select.value;
        const panel = document.createElement('div');
        panel.className = 'gc-inline-topic'; panel.hidden = true;
        const input = document.createElement('input');
        input.type = 'text'; input.maxLength = 120; input.placeholder = 'Topic name';
        const add = document.createElement('button'); add.type = 'button'; add.className = 'gc-primary-btn'; add.textContent = 'Add';
        const cancel = document.createElement('button'); cancel.type = 'button'; cancel.className = 'gc-text-button'; cancel.textContent = 'Cancel';
        const error = document.createElement('div'); error.setAttribute('role','alert'); error.style.color = '#b3261e';
        panel.append(input, add, cancel, error); select.after(panel);
        select.addEventListener('change', () => {
            if (select.value === '__create_topic__') { select.value = previous; panel.hidden = false; input.focus(); }
            else { previous = select.value; panel.hidden = true; }
        });
        cancel.addEventListener('click', () => { panel.hidden = true; error.textContent = ''; });
        add.addEventListener('click', async () => {
            const name = input.value.trim(); if (!name) { error.textContent = 'Topic name is required.'; return; }
            add.disabled = true; cancel.disabled = true; error.textContent = '';
            try {
                const response = await fetch(base + '/api/create', {method:'POST', credentials:'same-origin', headers:{'Content-Type':'application/x-www-form-urlencoded','Accept':'application/json'}, body:new URLSearchParams({classroomId:classroomId,topicName:name})});
                const data = await response.json();
                if (!response.ok || !data.success) throw new Error(data.message || 'Could not create topic.');
                pickers.forEach(p => { if (!Array.from(p.options).some(o => o.value === data.topicName)) p.add(new Option(data.topicName,data.topicName)); });
                select.value = data.topicName; previous = select.value; input.value = ''; panel.hidden = true;
            } catch(e) { error.textContent = e.message || 'Could not create topic.'; }
            finally { add.disabled = false; cancel.disabled = false; }
        });
        input.addEventListener('keydown', e => { if(e.key === 'Enter'){e.preventDefault();add.click();} });
        select.form.addEventListener('submit', e => { if(!panel.hidden){e.preventDefault();error.textContent = 'Add or cancel the new topic first.';} });
    });
})();
</script>








