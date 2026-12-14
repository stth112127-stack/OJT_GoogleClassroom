<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<c:url var="classUrl" value="/classroom/dashboard"><c:param name="page" value="classroom"/><c:param name="id" value="${selectedClass.classroomId}"/></c:url>

<style>

.gc-assignment-expand summary{padding:10px 0;cursor:pointer}.gc-assignment-expand a{color:#0b57d0;text-decoration:none}.gc-assignment-expand a:hover{text-decoration:underline}

.gc-classwork-card{display:flex;gap:14px;padding:18px 8px;border-bottom:1px solid #dadce0;text-decoration:none;color:inherit}

.gc-classwork-card:hover{background:#f8f9fa}

.gc-cw-icon{width:40px;height:40px;border-radius:50%;background:#e8f0fe;color:#1967d2;display:flex;align-items:center;justify-content:center;font-size:19px;flex-shrink:0}

.gc-cw-body{flex:1;min-width:0}

.gc-cw-title{font-size:15px;font-weight:500;color:#202124;text-decoration:none}

.gc-cw-title:hover{text-decoration:underline}

.gc-cw-meta{font-size:12px;color:#5f6368;margin-top:4px}

.gc-cw-desc{font-size:13px;color:#5f6368;margin-top:6px;overflow-wrap:anywhere}

.gc-cw-stats{font-size:12px;color:#5f6368;margin-top:8px;display:flex;gap:14px;flex-wrap:wrap}

.gc-cw-badge{font-size:11px;padding:2px 8px;border-radius:10px;margin-left:8px;vertical-align:middle}

.gc-cw-badge.draft{background:#fef7e0;color:#b06000}

.gc-cw-badge.scheduled{background:#e8f0fe;color:#1967d2}

.gc-cw-menu{position:relative;flex-shrink:0}

.gc-cw-menu summary{list-style:none;cursor:pointer;padding:6px 10px;border-radius:50%;color:#5f6368}

.gc-cw-menu summary::-webkit-details-marker{display:none}

.gc-cw-menu div{position:absolute;right:0;top:34px;background:#fff;box-shadow:0 3px 14px #0003;border-radius:8px;min-width:160px;padding:6px;z-index:30;text-align:left}

.gc-cw-menu a,.gc-cw-menu button{display:block;width:100%;text-align:left;padding:10px 12px;border:0;background:#fff;cursor:pointer;font-size:13px;color:#3c4043;text-decoration:none;white-space:nowrap}

.gc-cw-menu a:hover,.gc-cw-menu button:hover{background:#f1f3f4}

.gc-editor-backdrop{position:fixed;inset:0;background:#0006;display:none;align-items:flex-start;justify-content:center;z-index:2000;overflow-y:auto;padding:40px 12px}

.gc-editor-backdrop.open{display:flex}

.gc-editor{background:#fff;border-radius:12px;width:min(100%,760px);padding:0;box-shadow:0 8px 30px #0004}

.gc-editor-head{display:flex;align-items:center;justify-content:space-between;padding:16px 22px;border-bottom:1px solid #e0e0e0}

.gc-editor-head h2{margin:0;font-size:20px;font-weight:500}

.gc-editor-body{padding:18px 22px;max-height:70vh;overflow-y:auto}

.gc-editor-foot{display:flex;justify-content:flex-end;gap:8px;padding:12px 22px;border-top:1px solid #e0e0e0;flex-wrap:wrap}

.gc-editor label{display:block;font-size:12px;color:#5f6368;margin-top:12px}

.gc-editor .gc-input,.gc-editor .gc-textarea{width:100%;margin-top:4px}

.gc-editor-row{display:flex;gap:12px;flex-wrap:wrap}

.gc-editor-row>div{flex:1 1 200px}

.gc-editor-section{border:1px solid #e0e0e0;border-radius:8px;padding:10px 12px;margin-top:14px}

.gc-editor-section h3{margin:0 0 4px;font-size:14px;font-weight:500}

.gc-check{display:flex;align-items:center;gap:8px;margin-top:10px;font-size:13px;color:#3c4043}

.gc-reuse-list{max-height:340px;overflow:auto;border:1px solid #e0e0e0;border-radius:8px}

.gc-reuse-item{display:flex;gap:10px;align-items:flex-start;padding:10px 12px;border-bottom:1px solid #eee}

.gc-reuse-item:last-child{border-bottom:0}

.gc-assignment-expand summary{list-style:none;padding:10px 0;font-size:16px;display:flex;justify-content:space-between}.gc-assignment-expand summary:after{content:'⌄';color:#5f6368}.gc-assignment-expand[open] summary:after{content:'⌃'}.gc-expand-content{border-top:1px solid #dadce0;padding:16px 0 0}.gc-expand-footer{display:flex;justify-content:space-between;border-top:1px solid #dadce0;margin-top:18px;padding:14px 0 0}.gc-expand-footer a{color:#1967d2;text-decoration:none;font-weight:500}.gc-cw-stats{gap:24px;font-size:14px}.gc-cw-desc{font-size:14px;color:#202124}.gc-classwork-card:has(.gc-assignment-expand[open]){border:1px solid #dadce0;border-radius:8px;padding:18px;background:white}

.gc-classwork-card:has(.gc-assignment-expand){padding:0;align-items:flex-start;gap:0;position:relative}.gc-classwork-card:has(.gc-assignment-expand)>.gc-cw-icon{position:absolute;top:15px;left:18px;z-index:1;pointer-events:none;background:#fce0c9;color:#a34c00}.gc-classwork-card:has(.gc-assignment-expand)>.gc-cw-menu{position:absolute;right:12px;top:18px}.gc-assignment-expand summary{min-height:70px;padding:22px 58px 22px 76px;align-items:center;font-size:17px;font-weight:400}.gc-assignment-expand summary:after{display:none}.gc-post-date{font-size:14px;color:#5f6368;margin-left:auto}.gc-assignment-expand[open] summary{background:#eceff1;outline:2px solid #00658a;outline-offset:-2px;border-radius:12px}.gc-classwork-card:has(.gc-assignment-expand[open]){padding:0;border:0;border-radius:12px;background:#eef2f7;margin:10px 0}.gc-expand-content{position:relative;padding:22px 26px 0;border:0}.gc-due{font-size:13px;font-weight:600;margin-bottom:26px}.gc-expand-content>.gc-cw-meta{display:none}.gc-review-counts{display:flex;justify-content:flex-end;margin:0 0 20px;gap:0}.gc-review-counts span{padding:0 20px;border-left:1px solid #c7cdd4}.gc-review-counts strong{display:block;font-size:30px;font-weight:400}.gc-expand-footer{margin:20px -26px 0;padding:12px 26px;align-items:center}.gc-expand-footer a:nth-child(2){background:#c2e7ff;color:#004a77;border-radius:28px;padding:12px 24px}.gc-cw-desc{color:#202124;font-size:15px}.gc-assignment-expand summary:hover{text-decoration:none}

#gcEditorModal, #gcReuseModal { z-index: 99999; }

#gcEditorModal.open, #gcReuseModal.open { display:flex !important; }

/* Question editor only */

#gcQuestionSection [hidden], #gcEditorForm [hidden] { display:none !important; }

.gc-choice-hint {font-size:13px;color:#5f6368;margin:14px 0 8px;}

.gc-choice-row {display:flex;align-items:center;gap:12px;margin:8px 0;}

.gc-choice-circle {width:18px;height:18px;border:2px solid #80868b;border-radius:50%;flex-shrink:0;}

.gc-choice-row .gc-input {flex:1;min-width:0;margin:0;}

.gc-remove-choice {border:0;background:transparent;color:#5f6368;font-size:22px;width:36px;height:36px;border-radius:50%;cursor:pointer;}

.gc-remove-choice:hover {background:#e8eaed;}

.gc-remove-choice:disabled {opacity:.35;cursor:default;}

.gc-add-choice {margin:8px 0;color:#0b57d0;}

.gc-short-preview {margin-top:16px;padding:12px 4px;border-bottom:1px dashed #9aa0a6;color:#80868b;font-size:14px;}

.gc-question-error {color:#b3261e;font-size:13px;margin:10px 0;}


/* CSS-only refresh. All existing form controls remain in their original order. */
.gc-classwork { width:100%; max-width:none!important; margin:0!important; min-width:0; }
.gc-classwork .gc-classwork-card { box-sizing:border-box; border:1px solid #dce2eb!important; border-radius:12px; margin:0 0 10px; background:#fff; }
.gc-classwork .gc-classwork-card:hover { background:#f5f8fd; }
.gc-classwork .gc-classwork-card:has(.gc-assignment-expand[open]) { margin:0 0 10px; background:#fff; }
.gc-classwork .gc-classwork-card:has(.gc-assignment-expand)>.gc-cw-icon { background:#e8f0fe; color:#0b57d0; left:16px; top:14px; }
.gc-classwork .gc-assignment-expand summary { min-height:68px; padding:15px 60px 15px 72px; gap:12px; font-size:15px; font-weight:500; box-sizing:border-box; }
.gc-classwork .gc-assignment-expand summary>span:first-child { min-width:0; overflow-wrap:anywhere; }
.gc-classwork .gc-post-date { font-size:12px; font-weight:400; flex-shrink:0; }
.gc-classwork .gc-assignment-expand[open] summary { background:#edf3fc; outline:none; border-radius:11px 11px 0 0; }
.gc-classwork .gc-classwork-card:not(:has(.gc-assignment-expand)) { padding:16px; }
.gc-classwork .gc-info-card { margin-bottom:16px; }
#gcEditorModal { padding:0; background:#f5f7fb; overflow:hidden; }
#gcEditorModal.open { align-items:stretch; justify-content:stretch; }
#gcEditorModal>.gc-editor { width:100%; max-width:none; height:100%; min-width:0; margin:0; border-radius:0; box-shadow:none; background:#f5f7fb; }
#gcEditorForm { display:flex; flex-direction:column; height:100%; min-height:0; margin:0; }
#gcEditorForm>.gc-editor-head { flex:0 0 auto; background:#fff; padding:16px 28px; }
#gcEditorForm>.gc-editor-head h2 { font-size:22px; }
#gcEditorForm>.gc-editor-body { flex:1 1 auto; min-height:0; max-height:none; overflow:auto; overscroll-behavior:contain; display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); align-content:start; align-items:start; gap:12px 20px; padding:24px clamp(16px,3vw,48px); }
#gcEditorForm>.gc-editor-body>label:not(.gc-check), #gcEditorForm>#gcTitleInput, #gcEditorForm .gc-editor-body>#gcTitleInput, #gcEditorForm .gc-editor-body>#gcInstructionsInput, #gcEditorForm .gc-editor-body>#gcQuestionSection { grid-column:1/-1; }
#gcEditorForm .gc-editor-body>.gc-editor-row, #gcEditorForm .gc-editor-body>.gc-editor-section { min-width:0; background:#fff; border:1px solid #dce2eb; border-radius:12px; padding:18px; margin:0; box-sizing:border-box; }
#gcEditorForm .gc-editor-body>.gc-editor-row { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:10px; }
#gcEditorForm .gc-editor-row>div { min-width:0; }
#gcEditorForm .gc-editor-row>div:first-child { grid-column:1/-1; }
#gcEditorForm .gc-input,#gcEditorForm .gc-textarea { box-sizing:border-box; min-width:0; background:#fff; border:1px solid #c5ccd6; border-radius:8px; padding:10px 12px; margin:4px 0 8px; font-size:14px; }
#gcEditorForm .gc-input:focus,#gcEditorForm .gc-textarea:focus { outline:2px solid #0b57d0; outline-offset:-1px; }
#gcEditorForm .gc-editor-body>label:not(.gc-check) { margin:0; font-size:14px; font-weight:500; color:#3c4043; }
#gcEditorForm .gc-editor-section h3 { font-size:16px; font-weight:600; }
#gcEditorForm #gcInstructionsInput { min-height:100px; }
#gcEditorForm .gc-textarea { min-height:84px; resize:vertical; }
#gcEditorForm select[multiple] { min-height:110px; }
#gcEditorForm input[type=file] { border:1px dashed #9aa9bf; background:#f8faff; }
#gcEditorForm input[type=file]::file-selector-button { border:0; border-radius:20px; background:#e8f0fe; color:#0b57d0; padding:8px 12px; margin-right:10px; cursor:pointer; }
#gcEditorForm #gcFileError:not([hidden]) { background:#fce8e6; border-radius:8px; padding:10px 12px; }
#gcEditorForm [aria-invalid=true] { border-color:#b3261e; }
#gcEditorForm .gc-editor-body>.gc-check { display:flex; gap:8px; align-items:center; margin:0; padding:12px; border-radius:8px; background:#fff; }
#gcEditorForm .gc-check input { accent-color:#0b57d0; flex-shrink:0; }
#gcEditorForm>.gc-editor-foot { flex:0 0 auto; background:#fff; padding:12px 28px; margin:0; }
#gcEditorForm .gc-editor-foot .gc-text-button { margin:0; padding:10px 14px; }
@media(max-width:800px) { #gcEditorForm>.gc-editor-body { grid-template-columns:minmax(0,1fr); padding:14px; } #gcEditorForm>.gc-editor-head,#gcEditorForm>.gc-editor-foot { padding:12px 16px; } .gc-classwork .gc-assignment-expand summary { flex-wrap:wrap; } .gc-classwork .gc-post-date { margin-left:0; } }

</style>

<div class="gc-classwork">

<c:if test="${param.error eq 'invalidPoints'}">

    <div class="gc-info-card"

         role="alert"

         style="color:#c5221f;">

        Points must be between 0 and 100.

    </div>

</c:if>

    <c:if test="${param.materialUpdated == '1'}">

        <div class="gc-info-card" style="color:#137333">Classwork saved.</div>

    </c:if>

    <c:if test="${param.error == 'classworkFailed'}">

        <div class="gc-info-card" style="color:#c5221f">Classwork could not be saved. Check the title, dates and attachments.</div>

    </c:if>

    <c:if test="${param.error == 'reuseFailed'}">

        <div class="gc-info-card" style="color:#c5221f">The post could not be reused.</div>

    </c:if>

    <c:if test="${param.error == 'submitFailed'}">

        <div class="gc-info-card" style="color:#c5221f">Your work could not be turned in.</div>

    </c:if>

    <div class="gc-classwork-header">

        <c:if test="${isTeacher}">

            <div class="gc-create-dropdown">

                <button type="button" class="gc-primary-btn" onclick="gcToggleCreateMenu()">+ Create</button>

                <div id="gcCreateMenu" class="gc-create-menu">

                    <button type="button" onclick="gcOpenEditor('ASSIGNMENT')"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg> Assignment</button>

                    <button type="button" onclick="gcOpenEditor('QUIZ')"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg> Quiz assignment</button>

                    <button type="button" onclick="gcOpenEditor('QUESTION')"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg> Question</button>

                    <a href="${classUrl}&amp;tab=material"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg> Material</a>

                    <button type="button" onclick="gcOpenReuse()"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg> Reuse post</button>

                    <hr>

                    <button type="button" onclick="gcCloseCreateMenu();openCreateTopicModal();"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg> Topic</button>

                </div>

            </div>

        </c:if>

    </div>

    <div class="gc-topic-toolbar">

        <fieldset class="gc-topic-filter"><legend>Topic filter</legend>

            <select id="gcTopicFilter" aria-label="Topic filter">

                <option value="all">All topics</option>

                <c:forEach var="t" items="${topics}">

                    <option value="${t.topicId}"><c:out value="${t.topicName}"/></option>

                </c:forEach>

            </select>

        </fieldset>

        <button type="button" id="gcCollapseTopics" class="gc-text-button">⌃ Collapse all</button>

    </div>

    <c:if test="${isTeacher}">

        <jsp:include page="topic-modal.jsp"/>

    </c:if>

    <div id="gcTopicGroups">

        <c:forEach var="t" items="${topics}">

            <section class="gc-topic-group" data-key="${t.topicId}" data-topic="<c:out value='${t.topicName}'/>">

                <header class="gc-topic-heading">

                    <h2><c:out value="${t.topicName}"/></h2>

                    <button type="button" class="gc-topic-toggle" aria-expanded="true" aria-label="Collapse topic">⌃</button>

                    <c:if test="${isTeacher}">

                        <details class="gc-topic-menu"><summary aria-label="Topic options">⋮</summary>

                            <div>

                                <button type="button" data-id="${t.topicId}" data-name="<c:out value='${t.topicName}'/>" onclick="this.closest('details').open=false;openRenameTopicModal(this.dataset.id,this.dataset.name)">Rename</button>

                                <button type="button" data-id="${t.topicId}" data-name="<c:out value='${t.topicName}'/>" onclick="this.closest('details').open=false;openDeleteTopicModal(this.dataset.id,this.dataset.name)">Delete</button>

                            </div>

                        </details>

                    </c:if>

                </header>

                <div class="gc-topic-items">

                    <c:forEach var="as" items="${assignments}">

                        <c:if test="${(isTeacher or as.published) and not empty as.topic and fn:toLowerCase(as.topic) eq fn:toLowerCase(t.topicName)}">

                            <div class="gc-classwork-card">

                                <div class="gc-cw-icon">

                                    <c:choose>

                                        <c:when test="${as.quiz}"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:when>

                                        <c:when test="${as.question}"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:when>

                                        <c:otherwise><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:otherwise>

                                    </c:choose>

                                </div>

                                <div class="gc-cw-body">

                                    <details class="gc-assignment-expand"><summary class="gc-cw-title" style="cursor:pointer"><span><c:out value="${as.title}"/></span><span class="gc-post-date"><c:choose><c:when test="${as.draft}">Draft</c:when><c:when test="${as.scheduled}">Scheduled</c:when><c:otherwise>Posted <fmt:formatDate value="${as.createdAt}" pattern="MMM d"/></c:otherwise></c:choose></span></summary><div class="gc-expand-content"><div class="gc-due"><c:choose><c:when test="${empty as.dueDate}">No due date</c:when><c:otherwise>Due <fmt:formatDate value="${as.dueDate}" pattern="MMM d, h:mm a"/></c:otherwise></c:choose></div>

                                    <c:if test="${as.draft}"><span class="gc-cw-badge draft">Draft</span></c:if>

                                    <c:if test="${as.scheduled}"><span class="gc-cw-badge scheduled">Scheduled</span></c:if>

                                    <div class="gc-cw-meta">

                                        <c:if test="${not empty as.teacherName}"><c:out value="${as.teacherName}"/></c:if>

                                        <c:choose>

                                            <c:when test="${as.quiz}"> · Quiz</c:when>

                                            <c:when test="${as.question}"> · Question</c:when>

                                            <c:otherwise> · Assignment</c:otherwise>

                                        </c:choose>

                                        <c:if test="${not empty as.dueDate}"> · Due <fmt:formatDate value="${as.dueDate}" pattern="MMM d, h:mm a"/></c:if>

                                        <c:if test="${as.maxPoints != null}"> · <c:out value="${as.maxPoints}"/> pts</c:if>

                                    </div>

                                    <c:if test="${not empty as.description}">

                                        <div class="gc-cw-desc"><c:out value="${as.description}"/></div>

                                    </c:if>

                                    <c:if test="${not empty as.attachments}">

                                        <div class="gc-cw-meta">

                                            <c:forEach var="att" items="${as.attachments}">

                                                <c:choose>

                                                    <c:when test="${not empty att.linkUrl}">

                                                        <a href="<c:out value='${att.linkUrl}'/>" target="_blank" rel="noopener noreferrer">🔗 Link</a>

                                                    </c:when>

                                                    <c:otherwise>

                                                        <a href="${ctx}/classroom/classwork/attachment/download?attachmentId=${att.attachmentId}"><c:out value="${att.originalName}"/></a>

                                                    </c:otherwise>

                                                </c:choose>

                                                &nbsp;

                                            </c:forEach>

                                        </div>

                                    </c:if>

                                    <c:if test="${isTeacher}">

                                        <div class="gc-cw-stats gc-review-counts"><span><strong>${as.toReviewCount}</strong>To review</span><span><strong>${as.assignedCount}</strong>Assigned</span></div>

                                    </c:if>

                                    <c:if test="${not isTeacher}">

                                        <c:set var="mine" value="${mySubmissions[as.assignmentId]}"/>

                                        <div class="gc-cw-stats">

                                            <c:choose>

                                                <c:when test="${not empty mine and mine.turnedIn}">

                                                    <span style="color:#137333">✓ Turned in</span>

                                                    <c:if test="${mine.late}"><span style="color:#b06000">Late</span></c:if>

                                                    <c:if test="${mine.returned and mine.grade != null}"><span>Grade: <c:out value="${mine.grade}"/><c:if test="${as.maxPoints != null}"> / <c:out value="${as.maxPoints}"/></c:if></span></c:if>

                                                </c:when>

                                                <c:otherwise>

                                                    <span style="color:#c5221f">Assigned</span>

                                                </c:otherwise>

                                            </c:choose>

                                            <a href="${ctx}/classroom/classwork?id=${as.assignmentId}">Open</a>

                                        </div>

                                    </c:if>

                                <div class="gc-expand-footer"><a href="${ctx}/classroom/classwork?id=${as.assignmentId}&amp;view=instructions">View instructions</a><c:if test="${isTeacher}"> <a href="${ctx}/classroom/classwork?id=${as.assignmentId}&amp;view=work">Review work</a></c:if></div></div></details>

</div>

                                <c:if test="${isTeacher}">

                                    <details class="gc-cw-menu"><summary aria-label="Classwork options">⋮</summary>

                                        <div>

                                            <a href="${ctx}/classroom/classwork?id=${as.assignmentId}">Edit / open</a>

                                            <c:if test="${not as.published}">

                                                <form method="post" action="${ctx}/classroom/classwork/publish" style="margin:0;">

                                                    <input type="hidden" name="assignmentId" value="${as.assignmentId}">

                                                    <button type="submit">Publish now</button>

                                                </form>

                                            </c:if>

                                            <form method="post" action="${ctx}/classroom/classwork/delete" style="margin:0;" onsubmit="return confirm('Delete this classwork? This cannot be undone.');">

                                                <input type="hidden" name="assignmentId" value="${as.assignmentId}">

                                                <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                                                <button type="submit" style="color:#c5221f;">Delete</button>

                                            </form>

                                        </div>

                                    </details>

                                </c:if>

                            </div>

                        </c:if>

                    </c:forEach>

                    <c:forEach var="m" items="${materials}">

                        <c:if test="${(isTeacher or m.published) and not empty m.topic and fn:toLowerCase(m.topic) eq fn:toLowerCase(t.topicName)}">

                            <div class="gc-classwork-card">

                                <div class="gc-cw-icon"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></div>

                                <div class="gc-cw-body">

                                    <a class="gc-cw-title" href="${classUrl}&amp;tab=classwork&amp;materialId=${m.materialId}"><c:out value="${m.title}"/></a>

                                    <div class="gc-cw-meta">Material<c:if test="${isTeacher and not m.published}"> · Draft</c:if></div>

                                    <c:if test="${not empty m.description}"><div class="gc-cw-desc"><c:out value="${m.description}"/></div></c:if>

                                </div>

                                <c:if test="${isTeacher}">

                                    <details class="gc-cw-menu"><summary aria-label="Material options">⋮</summary>

                                        <div>

                                            <a href="${classUrl}&amp;tab=classwork&amp;materialId=${m.materialId}">Edit / open</a>

                                            <form method="post" action="${ctx}/material/delete" style="margin:0;" onsubmit="return confirm('Delete this material and its files?');">

                                                <input type="hidden" name="materialId" value="${m.materialId}">

                                                <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                                                <button type="submit" style="color:#c5221f;">Delete</button>

                                            </form>

                                        </div>

                                    </details>

                                </c:if>

                            </div>

                        </c:if>

                    </c:forEach>

                </div>

            </section>

        </c:forEach>

        <section class="gc-topic-group" data-key="none">

            <header class="gc-topic-heading"><h2>No topic</h2><button type="button" class="gc-topic-toggle" aria-expanded="true" aria-label="Collapse topic">⌃</button></header>

            <div class="gc-topic-items">

                <c:forEach var="as" items="${assignments}">

                    <c:if test="${(isTeacher or as.published) and empty as.topic}">

                        <div class="gc-classwork-card">

                            <div class="gc-cw-icon">

                                <c:choose>

                                    <c:when test="${as.quiz}"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:when>

                                    <c:when test="${as.question}"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:when>

                                    <c:otherwise><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:otherwise>

                                </c:choose>

                            </div>

                            <div class="gc-cw-body">

                                <details class="gc-assignment-expand"><summary class="gc-cw-title" style="cursor:pointer"><span><c:out value="${as.title}"/></span><span class="gc-post-date"><c:choose><c:when test="${as.draft}">Draft</c:when><c:when test="${as.scheduled}">Scheduled</c:when><c:otherwise>Posted <fmt:formatDate value="${as.createdAt}" pattern="MMM d"/></c:otherwise></c:choose></span></summary><div class="gc-expand-content"><div class="gc-due"><c:choose><c:when test="${empty as.dueDate}">No due date</c:when><c:otherwise>Due <fmt:formatDate value="${as.dueDate}" pattern="MMM d, h:mm a"/></c:otherwise></c:choose></div>

                                <c:if test="${as.draft}"><span class="gc-cw-badge draft">Draft</span></c:if>

                                <c:if test="${as.scheduled}"><span class="gc-cw-badge scheduled">Scheduled</span></c:if>

                                <div class="gc-cw-meta">

                                    <c:choose>

                                        <c:when test="${as.quiz}">Quiz</c:when>

                                        <c:when test="${as.question}">Question</c:when>

                                        <c:otherwise>Assignment</c:otherwise>

                                    </c:choose>

                                    <c:if test="${not empty as.dueDate}"> · Due <fmt:formatDate value="${as.dueDate}" pattern="MMM d, h:mm a"/></c:if>

                                    <c:if test="${as.maxPoints != null}"> · <c:out value="${as.maxPoints}"/> pts</c:if>

                                </div>

                                <c:if test="${not empty as.description}"><div class="gc-cw-desc"><c:out value="${as.description}"/></div></c:if><c:forEach var="att" items="${as.attachments}"><p><c:choose><c:when test="${not empty att.linkUrl}"><a href="<c:out value='${att.linkUrl}'/>" target="_blank" rel="noopener noreferrer">Link</a></c:when><c:otherwise><a href="${ctx}/classroom/classwork/attachment/download?attachmentId=${att.attachmentId}"><c:out value="${att.originalName}"/></a></c:otherwise></c:choose></p></c:forEach><c:if test="${isTeacher}"><div class="gc-cw-stats gc-review-counts"><span><strong>${as.toReviewCount}</strong>To review</span><span><strong>${as.assignedCount}</strong>Assigned</span></div></c:if>

                                <c:if test="${not isTeacher}">

                                    <c:set var="mine" value="${mySubmissions[as.assignmentId]}"/>

                                    <div class="gc-cw-stats">

                                        <c:choose>

                                            <c:when test="${not empty mine and mine.turnedIn}"><span style="color:#137333">✓ Turned in</span></c:when>

                                            <c:otherwise><span style="color:#c5221f">Assigned</span></c:otherwise>

                                        </c:choose>

                                        <a href="${ctx}/classroom/classwork?id=${as.assignmentId}">Open</a>

                                    </div>

                                </c:if>

                            <div class="gc-expand-footer"><a href="${ctx}/classroom/classwork?id=${as.assignmentId}&amp;view=instructions">View instructions</a><c:if test="${isTeacher}"> <a href="${ctx}/classroom/classwork?id=${as.assignmentId}&amp;view=work">Review work</a></c:if></div></div></details>

</div>

                            <c:if test="${isTeacher}">

                                <details class="gc-cw-menu"><summary aria-label="Classwork options">⋮</summary>

                                    <div>

                                        <a href="${ctx}/classroom/classwork?id=${as.assignmentId}">Edit / open</a>

                                        <form method="post" action="${ctx}/classroom/classwork/delete" style="margin:0;" onsubmit="return confirm('Delete this classwork?');">

                                            <input type="hidden" name="assignmentId" value="${as.assignmentId}">

                                            <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                                            <button type="submit" style="color:#c5221f;">Delete</button>

                                        </form>

                                    </div>

                                </details>

                            </c:if>

                        </div>

                    </c:if>

                </c:forEach>

                <c:forEach var="m" items="${materials}">

                    <c:if test="${(isTeacher or m.published) and empty m.topic}">

                        <div class="gc-classwork-card">

                            <div class="gc-cw-icon"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></div>

                            <div class="gc-cw-body">

                                <a class="gc-cw-title" href="${classUrl}&amp;tab=classwork&amp;materialId=${m.materialId}"><c:out value="${m.title}"/></a>

                                <div class="gc-cw-meta">Material<c:if test="${isTeacher and not m.published}"> · Draft</c:if></div>

                            </div>

                            <c:if test="${isTeacher}">

                                <details class="gc-cw-menu"><summary aria-label="Material options">⋮</summary>

                                    <div>

                                        <a href="${classUrl}&amp;tab=classwork&amp;materialId=${m.materialId}">Edit / open</a>

                                        <form method="post" action="${ctx}/material/delete" style="margin:0;" onsubmit="return confirm('Delete this material and its files?');">

                                            <input type="hidden" name="materialId" value="${m.materialId}">

                                            <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                                            <button type="submit" style="color:#c5221f;">Delete</button>

                                        </form>

                                    </div>

                                </details>

                            </c:if>

                        </div>

                    </c:if>

                </c:forEach>

            </div>

        </section>

    </div>

    <div id="gcTopicEmpty" class="gc-empty-classwork" hidden><h2>Classwork</h2><p>No classwork yet.</p></div>

    <c:if test="${not empty selectedMaterial}">

        <div class="gc-info-card" style="margin-top:20px;">

            <h3 style="margin-top:0;"><c:out value="${selectedMaterial.title}"/></h3>

            <c:if test="${not empty selectedMaterial.topic}"><p class="gc-muted" style="margin-top:0;">Topic: <c:out value="${selectedMaterial.topic}"/></p></c:if>

            <c:if test="${not empty selectedMaterial.description}"><div style="white-space:pre-wrap;margin-top:8px;"><c:out value="${selectedMaterial.description}"/></div></c:if>

            <c:if test="${not empty selectedMaterial.fileUrl}"><p style="margin-top:8px;"><a href="<c:out value='${selectedMaterial.fileUrl}'/>" target="_blank" rel="noopener noreferrer">Open link</a></p></c:if>

            <c:if test="${not empty selectedMaterial.attachments}">

                <div style="margin-top:8px;"><b>Files:</b>

                    <c:forEach var="att" items="${selectedMaterial.attachments}">

                        <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">

                            <a href="${ctx}/material/download?attachmentId=${att.attachmentId}"><c:out value="${att.originalName}"/></a>

                            <c:if test="${isTeacher}">

                                <form method="post" action="${ctx}/material/attachment/delete" style="margin:0;display:inline;" onsubmit="return confirm('Remove this attachment?');">

                                    <input type="hidden" name="attachmentId" value="${att.attachmentId}">

                                    <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                                    <input type="hidden" name="materialId" value="${selectedMaterial.materialId}">

                                    <button type="submit" class="gc-text-button" style="font-size:12px;color:#c5221f;">Remove</button>

                                </form>

                            </c:if>

                        </div>

                    </c:forEach>

                </div>

            </c:if>

            <c:if test="${isTeacher}">

                <details style="margin-top:12px;">

                    <summary style="cursor:pointer;color:#0b57d0;font-size:14px;">Edit material</summary>

                    <form method="post" action="${ctx}/material/update" style="margin-top:10px;">

                        <input type="hidden" name="materialId" value="${selectedMaterial.materialId}">

                        <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                        <label style="font-size:12px;color:#5f6368;">Title (required)</label>

                        <input class="gc-input" type="text" name="title" maxlength="200" required value="<c:out value='${selectedMaterial.title}'/>">

                        <label style="font-size:12px;color:#5f6368;">Description</label>

                        <textarea class="gc-textarea" name="description" maxlength="5000"><c:out value="${selectedMaterial.description}"/></textarea>

                        <label style="font-size:12px;color:#5f6368;">Link (optional, http/https)</label>

                        <input class="gc-input" type="url" name="fileUrl" maxlength="500" value="<c:out value='${selectedMaterial.fileUrl}'/>">

                        <label style="font-size:12px;color:#5f6368;">Topic</label>

                        <select class="gc-input gc-topic-picker" name="topic">

                            <option value="">No topic</option>

                            <c:forEach var="t" items="${topics}">

                                <option value="<c:out value='${t.topicName}'/>" <c:if test="${selectedMaterial.topic eq t.topicName}">selected</c:if>><c:out value="${t.topicName}"/></option>

                            </c:forEach>

                        </select>

                        <label class="gc-check"><input type="checkbox" name="published" <c:if test="${selectedMaterial.published}">checked</c:if>> Published</label>

                        <div style="margin-top:10px;"><button type="submit" class="gc-primary-btn">Save changes</button></div>

                    </form>

                </details>

            </c:if>

        </div>

    </c:if>

</div>

<c:if test="${isTeacher}">

    <div id="gcEditorModal" class="gc-editor-backdrop" role="dialog" aria-modal="true">

        <div class="gc-editor">

            <form id="gcEditorForm" method="post" action="${ctx}/classroom/classwork/create" enctype="multipart/form-data">

                <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                <input type="hidden" name="classworkType" id="gcEditorType" value="ASSIGNMENT">

                <input type="hidden" name="status" id="gcEditorStatus" value="PUBLISHED">

                <div class="gc-editor-head">

                    <h2 id="gcEditorTitle">Assignment</h2>

                    <button type="button" class="gc-icon-button" onclick="gcCloseEditor()" aria-label="Close">×</button>

                </div>

                <div class="gc-editor-body">

                    <label id="gcTitleLabel" for="gcTitleInput">Title (required)</label>

                    <input class="gc-input" type="text" name="title" id="gcTitleInput" maxlength="200" required>

                    <label id="gcInstructionsLabel">Instructions</label>

                    <textarea class="gc-textarea" name="description" id="gcInstructionsInput" maxlength="5000" rows="4"></textarea>

                    <div class="gc-editor-section" id="gcQuestionSection" style="display:none;">

                        <label for="gcQuestionKind">Answer type</label>

                        <select class="gc-input" name="questionKind" id="gcQuestionKind" onchange="gcSyncQuestionKind()">

                            <option value="SHORT_ANSWER">Short answer</option>

                            <option value="MULTIPLE_CHOICE">Multiple choice</option>

                        </select>

                        <input type="hidden" name="questionText" id="gcQuestionText">

                        <input type="hidden" name="questionOptionsText" id="gcQuestionOptionsText">

                        <div id="gcChoicePanel" hidden>

                            <p class="gc-choice-hint">Add at least two answer choices. Students select one answer.</p>

                            <div id="gcChoiceList"></div>

                            <button type="button" class="gc-text-button gc-add-choice" onclick="gcAddChoice('', true)">+ Add option</button>

                        </div>

                        <div id="gcShortPreview" class="gc-short-preview">Student's short answer</div>

                        <p id="gcQuestionError" role="alert" class="gc-question-error" hidden></p>

                    </div>

                    <div class="gc-editor-row">

                        <div>

                            <label>Topic</label>

                            <select class="gc-input" name="topicId" id="gcEditorTopic">

                                <option value="">No topic</option>

                                <c:forEach var="t" items="${topics}">

                                    <option value="${t.topicId}"><c:out value="${t.topicName}"/></option>

                                </c:forEach>

                            </select>

                            <button type="button" class="gc-text-button" style="margin-top:6px;font-size:13px;" onclick="gcCreateTopicInline()">+ Create topic</button>

                        </div>

                        <div>

                            <label>Due date and time</label>

                            <input class="gc-input" type="datetime-local" name="dueDate">

                        </div>

                        <div id="gcPointsWrap">

                            <label>Points</label>

                            <input class="gc-input"

       type="number"

       name="maxPoints"

       min="0"

       max="100"

       step="1"

       oninput="this.setCustomValidity('')"

       oninvalid="this.setCustomValidity('Points must be an integer between 0 and 100.')">

                        </div>

                    </div>

                    <div class="gc-editor-section">

                        <h3>Assign to</h3>

                        <label>Leave empty to assign to every student.</label>

                        <select class="gc-input" name="recipientIds" multiple size="5">

                            <c:forEach var="st" items="${students}">

                                <option value="${st.userId}"><c:out value="${st.fullName}"/></option>

                            </c:forEach>

                        </select>

                    </div>

                    <div class="gc-editor-section">

                        <h3>Attachments</h3>

                        <label>Files (max 25 MB each)</label>

                       <input class="gc-input" type="file" name="files" id="gcFiles"
                               multiple aria-describedby="gcFileError"
                               onchange="gcValidateFiles()">
                        <div id="gcFileError" role="alert"
                             style="color:#c5221f;font-size:13px;margin-top:8px;" hidden></div>
                        <label>Link (http/https)</label>
                        <input class="gc-input" type="url" name="linkUrls" maxlength="500" placeholder="https://...">
                    </div>

                    <div class="gc-editor-section" id="gcRubricSection">

                        <h3>Rubric (optional)</h3>

                        <label>Rubric title</label>

                        <input class="gc-input" type="text" name="rubricTitle" maxlength="200">

                        <label>Criteria (one per line: Title | Description | Points)</label>

                        <textarea class="gc-textarea" name="rubricCriteriaText" rows="3"></textarea>

                    </div>

                    <label class="gc-check"><input type="checkbox" name="allowLate" checked> Allow late submissions</label>

                    <label class="gc-check"><input type="checkbox" name="allowEditAnswers" checked> Allow students to edit answers</label>

                    <label class="gc-check"><input type="checkbox" name="allowPeerReply"> Allow peer replies on comments</label>

                    <label class="gc-check"><input type="checkbox" name="showClassSummary"> Show class summary</label>

                </div>

                <div class="gc-editor-foot">

                    <button type="button" class="gc-text-button" onclick="gcCloseEditor()">Cancel</button>

                    <button type="button" class="gc-text-button" onclick="gcSubmitEditor('DRAFT')">Save draft</button>

                    <button type="button" class="gc-primary-btn" id="gcPublishButton" onclick="gcSubmitEditor('PUBLISHED')">Assign</button>

                </div>

            </form>

        </div>

    </div>

    <div id="gcReuseModal" class="gc-editor-backdrop" role="dialog" aria-modal="true">

        <div class="gc-editor" style="max-width:640px;">

            <form method="post" action="${ctx}/classroom/classwork/reuse">

                <input type="hidden" name="classroomId" value="${selectedClass.classroomId}">

                <div class="gc-editor-head"><h2>Reuse post</h2><button type="button" class="gc-icon-button" onclick="gcCloseReuse()">×</button></div>

                <div class="gc-editor-body">

                    <p class="gc-muted" style="margin-top:0;">Only the content is copied. Submissions, grades, comments and recipients are not.</p>

                    <div id="gcReuseList" class="gc-reuse-list"><p style="padding:12px;">Loading…</p></div>

                    <label>New post status</label>

                    <select class="gc-input" name="status">

                        <option value="DRAFT">Save as draft</option>

                        <option value="PUBLISHED">Publish now</option>

                    </select>

                </div>

                <div class="gc-editor-foot">

                    <button type="button" class="gc-text-button" onclick="gcCloseReuse()">Cancel</button>

                    <button type="submit" class="gc-primary-btn">Reuse</button>

                </div>

            </form>

        </div>

    </div>

</c:if>

<script>

(function () {

    const root = document.getElementById('gcTopicGroups');

    if (!root) return;

    const filter = document.getElementById('gcTopicFilter');

    const all = document.getElementById('gcCollapseTopics');

    const groups = Array.from(root.querySelectorAll('.gc-topic-group'));

    const none = groups.find(g => g.dataset.key === 'none');

    function hasItems(g) { return g.querySelector('.gc-topic-item, .gc-classwork-card') !== null; }

    function visible() { return groups.filter(g => !g.hidden && g !== none); }

    function setCollapsed(group, collapsed) {

        group.querySelector('.gc-topic-items').hidden = collapsed;

        const button = group.querySelector('.gc-topic-toggle');

        if (!button) return;

        button.textContent = collapsed ? '⌄' : '⌃';

        button.setAttribute('aria-expanded', String(!collapsed));

        button.setAttribute('aria-label', collapsed ? 'Expand topic' : 'Collapse topic');

    }

    function sync() {

        const shown = visible();

        if (all) {

            all.hidden = shown.length === 0;

            all.textContent = shown.length && shown.every(g => g.querySelector('.gc-topic-items').hidden)

                ? '⌄ Expand all' : '⌃ Collapse all';

        }

        const empty = document.getElementById('gcTopicEmpty');

        if (empty) empty.hidden = groups.some(g => !g.hidden);

    }

    function applyFilter() {

        groups.forEach(g => {

            g.hidden = !hasItems(g) || (filter.value !== 'all' && filter.value !== g.dataset.key);

        });

        sync();

    }

    groups.forEach(g => {

        const toggle = g.querySelector('.gc-topic-toggle');

        if (toggle) toggle.addEventListener('click', () => {

            setCollapsed(g, !g.querySelector('.gc-topic-items').hidden); sync();

        });

    });

    if (filter) filter.addEventListener('change', applyFilter);

    if (all) all.addEventListener('click', () => {

        const shown = visible();

        const collapse = !shown.every(g => g.querySelector('.gc-topic-items').hidden);

        shown.forEach(g => setCollapsed(g, collapse)); sync();

    });

    applyFilter();

})();

function gcCloseCreateMenu() {

    const menu = document.getElementById('gcCreateMenu');

    if (menu) menu.style.display = 'none';

}

function gcOpenEditor(type) {

    gcCloseCreateMenu();

    const modal = document.getElementById('gcEditorModal');

    if (!modal) return;

    document.getElementById('gcEditorType').value = type;

    document.getElementById('gcEditorStatus').value = 'PUBLISHED';

    const isQuestion = type === 'QUESTION';

    const form = document.getElementById('gcEditorForm');

    form.reset();

    gcValidateFiles();

    document.getElementById('gcEditorType').value = type;

    document.getElementById('gcEditorStatus').value = 'PUBLISHED';

    document.getElementById('gcQuestionSection').style.display = isQuestion ? 'block' : 'none';

    document.getElementById('gcTitleLabel').textContent = isQuestion ? 'Question (required)' : 'Title (required)';

    document.getElementById('gcTitleInput').placeholder = isQuestion ? 'Enter your question' : '';

    document.getElementById('gcInstructionsLabel').hidden = isQuestion;

    document.getElementById('gcInstructionsInput').hidden = isQuestion;

    document.getElementById('gcInstructionsInput').disabled = isQuestion;

    document.getElementById('gcRubricSection').hidden = isQuestion;

    document.getElementById('gcRubricSection').querySelectorAll('input, textarea').forEach(el => el.disabled = isQuestion);

    document.getElementById('gcPublishButton').textContent = isQuestion ? 'Ask' : 'Assign';

    document.getElementById('gcChoiceList').replaceChildren();

    gcAddChoice('', false);

    gcAddChoice('', false);

    gcSyncQuestionKind();

    gcQuestionError('');

    document.getElementById('gcPointsWrap').style.display = 'block';

    document.getElementById('gcEditorTitle').textContent =

        type === 'QUIZ' ? 'Quiz assignment' : (type === 'QUESTION' ? 'Question' : 'Assignment');

    modal.classList.add('open');

}

function gcCloseEditor() {

    const modal = document.getElementById('gcEditorModal');

    if (modal) modal.classList.remove('open');

}

function gcValidateFiles() {

    const input = document.getElementById('gcFiles');

    const error = document.getElementById('gcFileError');

    const oversized = Array.from(input.files).some(file => file.size > 25 * 1024 * 1024);

    const message = oversized ? 'File size must not exceed 25 MB.' : '';

    input.setCustomValidity(message);

    error.textContent = message;

    error.hidden = !oversized;

    input.setAttribute('aria-invalid', String(oversized));

    return !oversized;

}

function gcSubmitEditor(status) {

    const form = document.getElementById('gcEditorForm');

    if (!form) return;

    const files = document.getElementById('gcFiles');

    // File Size Validation

    if (!gcValidateFiles()) {

        files.scrollIntoView({block: 'center'});

        return;

    }

    document.getElementById('gcEditorStatus').value = status;

    if (form.reportValidity()) {

        form.requestSubmit();

    }

}

function gcQuestionError(message) {

    const el = document.getElementById('gcQuestionError');

    el.textContent = message;

    el.hidden = !message;

}

function gcRefreshChoices() {

    const rows = Array.from(document.querySelectorAll('#gcChoiceList .gc-choice-row'));

    rows.forEach((row, index) => {

        const input = row.querySelector('input');

        input.placeholder = 'Option ' + (index + 1);

        input.setAttribute('aria-label', input.placeholder);

        row.querySelector('button').disabled = rows.length <= 2;

    });

}

function gcAddChoice(value, focus) {

    const list = document.getElementById('gcChoiceList');

    const row = document.createElement('div');

    row.className = 'gc-choice-row';

    const circle = document.createElement('span');

    circle.className = 'gc-choice-circle';

    circle.setAttribute('aria-hidden', 'true');

    const input = document.createElement('input');

    input.type = 'text';

    input.className = 'gc-input';

    input.maxLength = 200;

    input.value = value || '';

    input.addEventListener('input', () => gcQuestionError(''));

    const remove = document.createElement('button');

    remove.type = 'button';

    remove.className = 'gc-remove-choice';

    remove.textContent = '×';

    remove.setAttribute('aria-label', 'Remove option');

    remove.addEventListener('click', () => {

        if (list.children.length > 2) row.remove();

        gcRefreshChoices();

        gcQuestionError('');

    });

    row.append(circle, input, remove);

    list.appendChild(row);

    gcRefreshChoices();

    if (focus) input.focus();

}

function gcSyncQuestionKind() {

    const isQuestion = document.getElementById('gcEditorType').value === 'QUESTION';

    const multiple = isQuestion && document.getElementById('gcQuestionKind').value === 'MULTIPLE_CHOICE';

    document.getElementById('gcChoicePanel').hidden = !multiple;

    document.getElementById('gcShortPreview').hidden = multiple;

    document.getElementById('gcChoiceList').querySelectorAll('input').forEach(el => el.disabled = !multiple);

    gcQuestionError('');

}

(function () {

    const form = document.getElementById('gcEditorForm');

    if (!form) return;

    form.addEventListener('submit', function (event) {

        if (!gcValidateFiles()) {

            event.preventDefault();

            return;

        }

        const text = document.getElementById('gcQuestionText');

        const options = document.getElementById('gcQuestionOptionsText');

        text.value = '';

        options.value = '';

        if (document.getElementById('gcEditorType').value !== 'QUESTION') return;

        const question = document.getElementById('gcTitleInput').value.trim();

        if (!question) {

            event.preventDefault();

            gcQuestionError('Enter a question.');

            document.getElementById('gcTitleInput').focus();

            return;

        }

        text.value = question;

        if (document.getElementById('gcQuestionKind').value === 'MULTIPLE_CHOICE') {

            const choices = Array.from(document.querySelectorAll('#gcChoiceList input')).map(el => el.value.trim());

            if (choices.length < 2 || choices.some(value => !value) || new Set(choices).size !== choices.length) {

                event.preventDefault();

                gcQuestionError('Enter at least two different, non-empty answer choices.');

                document.getElementById('gcQuestionError').scrollIntoView({block:'nearest'});

                return;

            }

            options.value = choices.join('\n');

        }

    });

})();

function gcOpenReuse() {

    gcCloseCreateMenu();

    const modal = document.getElementById('gcReuseModal');

    if (!modal) return;

    modal.classList.add('open');

    const list = document.getElementById('gcReuseList');

    list.innerHTML = '<p style="padding:12px;">Loading…</p>';

    fetch('${ctx}/classroom/classwork/reusable?classroomId=${selectedClass.classroomId}', { credentials: 'same-origin' })

        .then(r => r.ok ? r.json() : [])

        .then(items => {

            if (!items.length) {

                list.innerHTML = '<p style="padding:12px;">No other posts available to reuse.</p>';

                return;

            }

            list.innerHTML = items.map(item =>

                '<label class="gc-reuse-item"><input type="radio" name="sourceAssignmentId" value="' + item.assignmentId + '" required>' +

                '<span><strong>' + gcEscape(item.title) + '</strong><br><span style="font-size:12px;color:#5f6368;">' +

                gcEscape(item.classworkType || 'ASSIGNMENT') + (item.dueDate ? ' · due ' + gcEscape(String(item.dueDate)) : '') +

                '</span></span></label>'

            ).join('');

        })

        .catch(() => { list.innerHTML = '<p style="padding:12px;color:#c5221f;">Could not load posts.</p>'; });

}

function gcCreateTopicInline() {

    const name = (prompt('New topic name') || '').trim();

    if (!name) return;

    if (name.length > 120) { alert('Topic name must be 120 characters or fewer.'); return; }

    const body = new URLSearchParams();

    body.append('classroomId', '${selectedClass.classroomId}');

    body.append('topicName', name);

    fetch('${ctx}/classroom/topic/api/create', {

        method: 'POST',

        credentials: 'same-origin',

        headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },

        body: body.toString()

    })

        .then(r => r.json())

        .then(data => {

            if (!data || !data.success) {

                alert((data && data.message) || 'The topic could not be created.');

                return;

            }

            const select = document.getElementById('gcEditorTopic');

            if (!select) return;

            const option = document.createElement('option');

            option.value = data.topicId;

            option.textContent = data.topicName;

            select.appendChild(option);

            select.value = String(data.topicId);

        })

        .catch(() => alert('The topic could not be created.'));

}

function gcCloseReuse() {

    const modal = document.getElementById('gcReuseModal');

    if (modal) modal.classList.remove('open');

}

function gcEscape(value) {

    return String(value == null ? '' : value)

        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')

        .replace(/"/g, '&quot;').replace(/'/g, '&#39;');

}

</script>








