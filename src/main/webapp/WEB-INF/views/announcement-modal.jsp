<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>

<c:if test="${isTeacher}">

<dialog id="gcAnnouncementDialog"
        class="gc-ann-dialog">

    <form id="gcAnnouncementForm"
          method="post"
          action="${pageContext.request.contextPath}/classroom/announcement/create">

        <div class="gc-ann-header">

            <h2>Announcement</h2>

            <button type="button"
                    class="gc-ann-icon"
                    onclick="gcCloseAnnouncement()">
                ✕
            </button>

        </div>

        <div class="gc-ann-body">

            <label class="gc-ann-label">For</label>

            <div class="gc-ann-select-row">

                <!-- CLASS SELECTION -->

                <select name="classroomId"
                        id="gcAnnouncementClass"
                        class="gc-ann-select"
                        onchange="gcChangeAnnouncementClass()">

                    <c:forEach var="cls"
                               items="${teachingClasses}">

                        <option
                            value="${cls.classroomId}"
                            ${cls.classroomId == selectedClass.classroomId
                              ? 'selected' : ''}>

                            <c:out value="${cls.className}"/>

                        </option>

                    </c:forEach>

                </select>


                <!-- STUDENT SELECTION -->

                <div class="gc-recipient-wrapper">

                    <button type="button"
                            class="gc-recipient-button"
                            onclick="gcToggleRecipients()">

                        ♟
                        <span id="gcRecipientLabel">
                            All students
                        </span>
                        ▾

                    </button>

                    <div id="gcRecipientMenu"
                         class="gc-recipient-menu"
                         hidden>

                        <label class="gc-student-row">

                            <input type="checkbox"
                                   id="gcAllStudents"
                                   checked
                                   onchange="gcSelectAllStudents()">

                            All students

                        </label>

                        <hr>

                        <c:forEach var="cls"
                                   items="${teachingClasses}">

                            <div class="gc-student-group"
                                 data-class-id="${cls.classroomId}"
                                 hidden>

                                <c:forEach var="student"
                                    items="${announcementStudents[cls.classroomId]}">

                                    <label class="gc-student-row">

                                        <input type="checkbox"
                                               name="studentIds"
                                               value="${student.userId}"
                                               class="gc-student-check"
                                               onchange="gcUpdateRecipients()"
                                               checked
                                               disabled>

                                        <c:out
                                            value="${student.fullName}"/>

                                    </label>

                                </c:forEach>

                            </div>

                        </c:forEach>

                    </div>

                </div>

            </div>

            <input type="hidden"
                   name="allStudents"
                   id="gcAllStudentsValue"
                   value="true">


            <!-- RICH TEXT EDITOR -->

            <div class="gc-editor-wrapper">

                <div id="gcAnnouncementEditor"
                     class="gc-ann-editor"
                     contenteditable="true"
                     role="textbox"
                     aria-label="Announcement content"
                     aria-multiline="true"
                     data-placeholder="Announce something to your class"
                     oninput="gcValidatePost()"></div>

                <div class="gc-editor-toolbar">

                    <button type="button"
                            title="Bold"
                            onmousedown="event.preventDefault()"
                            onclick="gcFormat('bold')">

                        <b>B</b>

                    </button>

                    <button type="button"
                            title="Italic"
                            onmousedown="event.preventDefault()"
                            onclick="gcFormat('italic')">

                        <i>I</i>

                    </button>

                    <button type="button"
                            title="Underline"
                            onmousedown="event.preventDefault()"
                            onclick="gcFormat('underline')">

                        <u>U</u>

                    </button>

                    <button type="button"
                            title="Bullet list"
                            onmousedown="event.preventDefault()"
                            onclick="gcFormat('insertUnorderedList')">

                        ☷

                    </button>

                    <button type="button"
                            title="Clear formatting"
                            onmousedown="event.preventDefault()"
                            onclick="gcClearFormatting()">

                        T̸

                    </button>

                </div>

            </div>

            <input type="hidden"
                   name="content"
                   id="gcAnnouncementContent">


            <!-- LINK ATTACHMENT -->

            <div id="gcAnnouncementLinkBox"
                 class="gc-ann-link-box"
                 hidden>

                <input type="url"
                       name="linkUrl"
                       id="gcAnnouncementLink"
                       maxlength="2048"
                       placeholder="https://example.com">

                <button type="button"
                        class="gc-ann-icon"
                        onclick="gcRemoveLink()">

                    ✕

                </button>

            </div>

        </div>


        <!-- FOOTER -->

        <div class="gc-ann-footer">

            <button type="button"
                    class="gc-ann-icon"
                    title="Attach link"
                    onclick="gcToggleLink()">

                🔗

            </button>

            <div class="gc-ann-actions">

                <button type="button"
                        class="gc-ann-cancel"
                        onclick="gcCloseAnnouncement()">

                    Cancel

                </button>

                <button type="submit"
                        id="gcAnnouncementPost"
                        class="gc-ann-post"
                        disabled>

                    Post

                </button>

            </div>

        </div>

    </form>

</dialog>

</c:if>


<script>

function gcOpenAnnouncement() {

    const dialog =
        document.getElementById('gcAnnouncementDialog');

    if (!dialog) return;

    gcChangeAnnouncementClass();

    dialog.showModal();

    document.getElementById(
        'gcAnnouncementEditor').focus();
}


function gcCloseAnnouncement() {

    document.getElementById(
        'gcAnnouncementDialog').close();
}


function gcChangeAnnouncementClass() {

    const classId = document.getElementById(
        'gcAnnouncementClass').value;

    document.querySelectorAll(
        '.gc-student-group').forEach(function(group) {

        const active =
            group.dataset.classId === classId;

        group.hidden = !active;

        group.querySelectorAll(
            '.gc-student-check').forEach(function(input) {

            input.disabled = !active;
            input.checked = true;
        });
    });

    document.getElementById(
        'gcAllStudents').checked = true;

    document.getElementById(
        'gcAllStudentsValue').value = 'true';

    gcUpdateRecipients();
}


function gcActiveStudentChecks() {

    return Array.from(
        document.querySelectorAll(
            '.gc-student-check:not(:disabled)'));
}


function gcToggleRecipients() {

    const menu =
        document.getElementById('gcRecipientMenu');

    menu.hidden = !menu.hidden;
}


function gcSelectAllStudents() {

    const checked =
        document.getElementById(
            'gcAllStudents').checked;

    gcActiveStudentChecks().forEach(function(input) {

        input.checked = checked;
    });

    gcUpdateRecipients();
}


function gcUpdateRecipients() {

    const inputs = gcActiveStudentChecks();

    const selected = inputs.filter(function(input) {

        return input.checked;
    });

    const allCheckbox =
        document.getElementById('gcAllStudents');

    const all = inputs.length === 0
        ? allCheckbox.checked
        : selected.length === inputs.length;

    allCheckbox.checked = all;

    allCheckbox.indeterminate =
        selected.length > 0 && !all;

    document.getElementById(
        'gcAllStudentsValue').value =
            all ? 'true' : 'false';

    document.getElementById(
        'gcRecipientLabel').textContent =
            all ? 'All students'
                : selected.length + ' student(s)';

    gcValidatePost();
}


function gcFormat(command) {

    const editor =
        document.getElementById('gcAnnouncementEditor');

    editor.focus();

    document.execCommand(
        'styleWithCSS', false, false);

    document.execCommand(command, false, null);

    gcValidatePost();
}


function gcClearFormatting() {

    const editor =
        document.getElementById('gcAnnouncementEditor');

    editor.focus();

    document.execCommand(
        'removeFormat', false, null);

    const selection = window.getSelection();

    let node = selection.anchorNode;

    if (node && node.nodeType === Node.TEXT_NODE) {

        node = node.parentElement;
    }

    if (node && node.closest
            && node.closest('ul, ol')) {

        const list = node.closest('ul, ol');

        if (editor.contains(list)) {

            document.execCommand(
                list.tagName === 'UL'
                    ? 'insertUnorderedList'
                    : 'insertOrderedList',
                false,
                null);
        }
    }

    gcValidatePost();
}


function gcToggleLink() {

    const box =
        document.getElementById('gcAnnouncementLinkBox');

    box.hidden = !box.hidden;

    if (!box.hidden) {

        document.getElementById(
            'gcAnnouncementLink').focus();
    }
}


function gcRemoveLink() {

    document.getElementById(
        'gcAnnouncementLink').value = '';

    document.getElementById(
        'gcAnnouncementLinkBox').hidden = true;
}


function gcValidatePost() {

    const editor =
        document.getElementById('gcAnnouncementEditor');

    const post =
        document.getElementById('gcAnnouncementPost');

    if (!editor || !post) return;

    const text = editor.innerText.trim();

    const all =
        document.getElementById(
            'gcAllStudentsValue').value === 'true';

    const selected =
        gcActiveStudentChecks().some(function(input) {

            return input.checked;
        });

    post.disabled =
        text.length === 0
        || text.length > 5000
        || (!all && !selected);
}


(function() {

    const form =
        document.getElementById('gcAnnouncementForm');

    const editor =
        document.getElementById('gcAnnouncementEditor');

    if (!form || !editor) return;

    // Paste plain text to prevent unsafe HTML
    // entering the editable area.

    editor.addEventListener('paste', function(event) {

        event.preventDefault();

        const text =
            event.clipboardData.getData('text/plain');

        document.execCommand(
            'insertText', false, text);

        gcValidatePost();
    });

    editor.addEventListener('drop', function(event) {

        event.preventDefault();
    });

    form.addEventListener('submit', function(event) {

        gcValidatePost();

        if (document.getElementById(
                'gcAnnouncementPost').disabled) {

            event.preventDefault();

            return;
        }

        document.getElementById(
            'gcAnnouncementContent').value =
                editor.innerHTML;
    });

    document.addEventListener('click', function(event) {

        const menu =
            document.getElementById('gcRecipientMenu');

        if (menu && !event.target.closest(
                '.gc-recipient-wrapper')) {

            menu.hidden = true;
        }
    });

})();

</script>