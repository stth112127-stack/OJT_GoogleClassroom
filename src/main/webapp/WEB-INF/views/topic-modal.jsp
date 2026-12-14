<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>

.topic-modal-overlay {
    display: none;
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.45);
    z-index: 10000;
    align-items: center;
    justify-content: center;
}

.topic-modal-overlay.active {
    display: flex;
}

.topic-modal-box {
    width: 440px;
    max-width: calc(100% - 32px);
    background: #ffffff;
    border-radius: 12px;
    padding: 24px;
    box-sizing: border-box;
    box-shadow: 0 8px 30px rgba(0,0,0,0.18);
    font-family: Arial, sans-serif;
}

.topic-modal-title {
    font-size: 22px;
    font-weight: 500;
    color: #202124;
    margin: 0 0 24px;
}

.topic-input-wrapper {
    position: relative;
    background: #f1f3f4;
    border-radius: 4px 4px 0 0;
    border-bottom: 1px solid #5f6368;
    padding: 10px 12px;
}

.topic-input-wrapper:focus-within {
    border-bottom: 2px solid #1967d2;
}

.topic-input-label {
    display: block;
    color: #5f6368;
    font-size: 12px;
    margin-bottom: 5px;
}

.topic-input {
    width: 100%;
    border: none;
    background: transparent;
    outline: none;
    font-size: 16px;
    color: #202124;
    box-sizing: border-box;
}

.topic-counter {
    text-align: right;
    font-size: 12px;
    color: #5f6368;
    margin-top: 6px;
}

.topic-modal-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 28px;
}

.topic-btn {
    border: none;
    background: transparent;
    border-radius: 4px;
    padding: 10px 18px;
    cursor: pointer;
    font-size: 14px;
    font-weight: 500;
}

.topic-btn-cancel {
    color: #5f6368;
}

.topic-btn-cancel:hover {
    background: #f1f3f4;
}

.topic-btn-primary {
    color: #ffffff;
    background: #1967d2;
}

.topic-btn-primary:hover {
    background: #185abc;
}

.topic-btn-primary:disabled {
    color: #9aa0a6;
    background: #f1f3f4;
    cursor: not-allowed;
}

.topic-btn-danger {
    color: #ffffff;
    background: #d93025;
}

.topic-delete-description {
    font-size: 14px;
    color: #5f6368;
    line-height: 1.7;
}

</style>


<!-- ==========================================
     CREATE TOPIC MODAL
=========================================== -->

<div id="createTopicModal"
     class="topic-modal-overlay">

    <div class="topic-modal-box"
         role="dialog"
         aria-modal="true"
         aria-labelledby="createTopicTitle">

        <h2 id="createTopicTitle"
            class="topic-modal-title">
            Add topic
        </h2>

        <form id="createTopicForm"
              method="post"
              action="${pageContext.request.contextPath}/classroom/topic/create">

            <input type="hidden"
                   name="classroomId"
                   value="<c:out value='${param.id}'/>">

            <div class="topic-input-wrapper">

                <label for="createTopicName"
                       class="topic-input-label">
                    Topic
                </label>

                <input type="text"
                       id="createTopicName"
                       name="topicName"
                       class="topic-input"
                       maxlength="120"
                       autocomplete="off"
                       required>

            </div>

            <div class="topic-counter">
                <span id="createTopicCounter">0</span>/120
            </div>

            <div class="topic-modal-footer">

                <button type="button"
                        class="topic-btn topic-btn-cancel"
                        onclick="closeTopicModal('createTopicModal')">
                    Cancel
                </button>

                <button type="submit"
                        id="createTopicSubmit"
                        class="topic-btn topic-btn-primary"
                        disabled>
                    Add
                </button>

            </div>

        </form>

    </div>

</div>


<!-- ==========================================
     RENAME TOPIC MODAL
=========================================== -->

<div id="renameTopicModal"
     class="topic-modal-overlay">

    <div class="topic-modal-box"
         role="dialog"
         aria-modal="true"
         aria-labelledby="renameTopicTitle">

        <h2 id="renameTopicTitle"
            class="topic-modal-title">
            Rename topic
        </h2>

        <form id="renameTopicForm"
              method="post"
              action="${pageContext.request.contextPath}/classroom/topic/rename">

            <input type="hidden"
                   id="renameTopicId"
                   name="topicId">

            <input type="hidden"
                   name="classroomId"
                   value="<c:out value='${param.id}'/>">

            <div class="topic-input-wrapper">

                <label for="renameTopicName"
                       class="topic-input-label">
                    Topic
                </label>

                <input type="text"
                       id="renameTopicName"
                       name="topicName"
                       class="topic-input"
                       maxlength="120"
                       autocomplete="off"
                       required>

            </div>

            <div class="topic-counter">
                <span id="renameTopicCounter">0</span>/120
            </div>

            <div class="topic-modal-footer">

                <button type="button"
                        class="topic-btn topic-btn-cancel"
                        onclick="closeTopicModal('renameTopicModal')">
                    Cancel
                </button>

                <button type="submit"
                        id="renameTopicSubmit"
                        class="topic-btn topic-btn-primary">
                    Save
                </button>

            </div>

        </form>

    </div>

</div>


<!-- ==========================================
     DELETE TOPIC MODAL
=========================================== -->

<div id="deleteTopicModal"
     class="topic-modal-overlay">

    <div class="topic-modal-box"
         role="dialog"
         aria-modal="true"
         aria-labelledby="deleteTopicTitle">

        <h2 id="deleteTopicTitle"
            class="topic-modal-title">
            Delete topic?
        </h2>

        <p class="topic-delete-description">

            Are you sure you want to delete

            <strong id="deleteTopicName"></strong>?

            Assignments and materials will not be deleted.
            They will be moved to No topic.

        </p>

        <form method="post"
              action="${pageContext.request.contextPath}/classroom/topic/delete">

            <input type="hidden"
                   id="deleteTopicId"
                   name="topicId">

            <input type="hidden"
                   name="classroomId"
                   value="<c:out value='${param.id}'/>">

            <div class="topic-modal-footer">

                <button type="button"
                        class="topic-btn topic-btn-cancel"
                        onclick="closeTopicModal('deleteTopicModal')">
                    Cancel
                </button>

                <button type="submit"
                        class="topic-btn topic-btn-danger">
                    Delete
                </button>

            </div>

        </form>

    </div>

</div>


<script>

// ==========================================
// OPEN CREATE TOPIC MODAL
// ==========================================

function openCreateTopicModal() {

    const input =
        document.getElementById("createTopicName");

    input.value = "";

    updateTopicInput(
        "createTopicName",
        "createTopicCounter",
        "createTopicSubmit"
    );

    document.getElementById("createTopicModal")
        .classList.add("active");

    setTimeout(function () {
        input.focus();
    }, 50);
}


// ==========================================
// OPEN RENAME TOPIC MODAL
// ==========================================

function openRenameTopicModal(topicId, topicName) {

    document.getElementById("renameTopicId")
        .value = topicId;

    const input =
        document.getElementById("renameTopicName");

    input.value = topicName;

    updateTopicInput(
        "renameTopicName",
        "renameTopicCounter",
        "renameTopicSubmit"
    );

    document.getElementById("renameTopicModal")
        .classList.add("active");

    setTimeout(function () {
        input.focus();
        input.select();
    }, 50);
}


// ==========================================
// OPEN DELETE TOPIC MODAL
// ==========================================

function openDeleteTopicModal(topicId, topicName) {

    document.getElementById("deleteTopicId")
        .value = topicId;

    document.getElementById("deleteTopicName")
        .textContent = topicName;

    document.getElementById("deleteTopicModal")
        .classList.add("active");
}


// ==========================================
// CLOSE MODAL
// ==========================================

function closeTopicModal(modalId) {

    document.getElementById(modalId)
        .classList.remove("active");
}


// ==========================================
// INPUT VALIDATION
// ==========================================

function updateTopicInput(inputId, counterId, buttonId) {

    const input =
        document.getElementById(inputId);

    const counter =
        document.getElementById(counterId);

    const button =
        document.getElementById(buttonId);

    counter.textContent = input.value.length;

    button.disabled =
        input.value.trim().length === 0 ||
        input.value.length > 120;
}


document.getElementById("createTopicName")
    .addEventListener("input", function () {

        updateTopicInput(
            "createTopicName",
            "createTopicCounter",
            "createTopicSubmit"
        );
    });


document.getElementById("renameTopicName")
    .addEventListener("input", function () {

        updateTopicInput(
            "renameTopicName",
            "renameTopicCounter",
            "renameTopicSubmit"
        );
    });


// ==========================================
// FORM VALIDATION
// ==========================================

document.getElementById("createTopicForm")
    .addEventListener("submit", function (event) {

        const input =
            document.getElementById("createTopicName");

        input.value = input.value.trim();

        if (!input.value || input.value.length > 120) {
            event.preventDefault();
            return;
        }

        document.getElementById("createTopicSubmit")
            .disabled = true;
    });


document.getElementById("renameTopicForm")
    .addEventListener("submit", function (event) {

        const input =
            document.getElementById("renameTopicName");

        input.value = input.value.trim();

        if (!input.value || input.value.length > 120) {
            event.preventDefault();
            return;
        }

        document.getElementById("renameTopicSubmit")
            .disabled = true;
    });


// ==========================================
// CLOSE WHEN CLICKING OUTSIDE
// ==========================================

document.querySelectorAll(".topic-modal-overlay")
    .forEach(function (modal) {

        modal.addEventListener("click", function (event) {

            if (event.target === modal) {
                modal.classList.remove("active");
            }

        });
    });


// ==========================================
// CLOSE WITH ESC KEY
// ==========================================

document.addEventListener("keydown", function (event) {

    if (event.key === "Escape") {

        document.querySelectorAll(".topic-modal-overlay.active")
            .forEach(function (modal) {
                modal.classList.remove("active");
            });
    }
});

</script>