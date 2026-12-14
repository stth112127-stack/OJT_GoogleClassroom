<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>
    .inv-overlay {
        display: none;
        position: fixed;
        inset: 0;
        background: rgba(0, 0, 0, .45);
        z-index: 9999;
        align-items: center;
        justify-content: center;
    }

    .inv-dialog {
        background: #fff;
        width: 560px;
        max-width: 94vw;
        max-height: 90vh;
        overflow-y: auto;
        border-radius: 12px;
        padding: 24px;
        font-family: Arial, sans-serif;
        box-shadow: 0 8px 30px #0003;
    }

    .inv-title {
        font-size: 22px;
        font-weight: 500;
        margin-bottom: 24px;
        color: #202124;
    }

    .inv-link-box {
        background: #f1f3f4;
        border-radius: 8px;
        padding: 14px;
        margin-bottom: 20px;
    }

    .inv-link-row {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-top: 8px;
    }

    .inv-link-row input {
        flex: 1;
        min-width: 0;
        border: none;
        background: transparent;
        color: #1967d2;
        outline: none;
    }

    .inv-search-box {
        border: 1px solid #80868b;
        border-radius: 5px;
        padding: 10px;
    }

    .inv-search-box:focus-within {
        border-color: #1a73e8;
    }

    .inv-search-input {
        width: 100%;
        border: none;
        outline: none;
        padding: 8px 0;
        font-size: 15px;
        box-sizing: border-box;
    }

    .inv-chips {
        display: flex;
        flex-wrap: wrap;
        gap: 6px;
    }

    .inv-chip {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        border: 1px solid #dadce0;
        border-radius: 20px;
        padding: 6px 10px;
        font-size: 13px;
        color: #3c4043;
    }

    .inv-chip button {
        border: none;
        background: transparent;
        cursor: pointer;
        font-size: 18px;
    }

    .inv-results {
        max-height: 240px;
        overflow-y: auto;
        margin-top: 6px;
    }

    .inv-result {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px;
        cursor: pointer;
        border-radius: 5px;
    }

    .inv-result:hover {
        background: #f1f3f4;
    }

    .inv-avatar {
        width: 38px;
        height: 38px;
        border-radius: 50%;
        background: #1a73e8;
        color: white;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
    }

    .inv-user-name {
        font-size: 14px;
        color: #202124;
    }

    .inv-user-email {
        font-size: 12px;
        color: #5f6368;
        margin-top: 4px;
    }

    .inv-footer {
        display: flex;
        justify-content: flex-end;
        gap: 10px;
        margin-top: 24px;
    }

    .inv-btn {
        border: none;
        padding: 10px 20px;
        border-radius: 5px;
        font-size: 14px;
        font-weight: 500;
        cursor: pointer;
    }

    .inv-btn-text {
        color: #1967d2;
        background: transparent;
    }

    .inv-btn-text:hover {
        background: #e8f0fe;
    }

    .inv-btn-primary {
        background: #1a73e8;
        color: white;
    }

    .inv-btn-primary:disabled {
        background: #dadce0;
        color: #80868b;
        cursor: not-allowed;
    }

    .inv-message {
        font-size: 13px;
        color: #5f6368;
        padding: 12px 0;
    }

    .inv-error {
        color: #d93025;
        font-size: 13px;
        margin-top: 10px;
    }
    
    #studentInviteModal .inv-link-box {
    display: none !important;
}
</style>

<div id="studentInviteModal"
     class="inv-overlay"
     role="dialog"
     aria-modal="true"
     aria-labelledby="invTitle"
     data-base-url="${pageContext.request.contextPath}/classroom/invitations">

    <div class="inv-dialog">

        <div class="inv-title" id="invTitle">
            Invite students
        </div>

        <div class="inv-link-box">

            <div style="font-size:14px;font-weight:500;">
                Invite link
            </div>

            <div class="inv-link-row">

                <input type="text"
                       id="invClassLink"
                       readonly>

                <button type="button"
                        class="inv-btn inv-btn-text"
                        onclick="copyStudentInviteLink()">
                    Copy
                </button>

            </div>

        </div>

        <div class="inv-search-box">

            <div id="invSelectedUsers"
                 class="inv-chips">
            </div>

            <input type="text"
                   id="invSearchInput"
                   class="inv-search-input"
                   placeholder="Type a name or email"
                   autocomplete="off">

        </div>

        <div id="invSearchResults"
             class="inv-results">
        </div>

        <div id="invError"
             class="inv-error">
        </div>

        <div class="inv-footer">

            <button type="button"
                    class="inv-btn inv-btn-text"
                    onclick="closeStudentInviteModal()">
                Cancel
            </button>

            <button type="button"
                    id="invSendButton"
                    class="inv-btn inv-btn-primary"
                    onclick="sendStudentInvitations()"
                    disabled>
                Invite
            </button>

        </div>

    </div>

</div>

<script>
(function () {

    const modal = document.getElementById(
        "studentInviteModal"
    );

    const searchInput = document.getElementById(
        "invSearchInput"
    );

    const results = document.getElementById(
        "invSearchResults"
    );

    const chips = document.getElementById(
        "invSelectedUsers"
    );

    const sendButton = document.getElementById(
        "invSendButton"
    );

    const errorBox = document.getElementById(
        "invError"
    );

    const baseUrl = modal.dataset.baseUrl;

    let classroomId = null;
    let selectedUsers = new Map();
    let searchTimer = null;
    let searchVersion = 0;
    let sending = false;


    // OPEN MODAL

    window.openStudentInviteModal = function (
        id, inviteLink
    ) {

        classroomId = id;

        searchVersion++;
        clearTimeout(searchTimer);

        selectedUsers.clear();

        searchInput.value = "";
        results.replaceChildren();
        errorBox.textContent = "";

        document.getElementById(
            "invClassLink"
        ).value = inviteLink || "";

        renderSelectedUsers();

        modal.style.display = "flex";

        searchInput.focus();
    };


    // CLOSE MODAL

    window.closeStudentInviteModal = function () {

        if (sending) return;

        searchVersion++;
        clearTimeout(searchTimer);

        modal.style.display = "none";

        selectedUsers.clear();

        results.replaceChildren();

        errorBox.textContent = "";
    };


    // COPY INVITE LINK

    window.copyStudentInviteLink = async function () {

        const input = document.getElementById(
            "invClassLink"
        );

        if (!input.value) {
            errorBox.textContent =
                "Invite link is not available.";
            return;
        }

        try {

            await navigator.clipboard.writeText(
                input.value
            );

            errorBox.textContent = "Link copied.";

        } catch (error) {

            input.select();

            errorBox.textContent =
                "Press Ctrl+C to copy the link.";
        }
    };


    // SEARCH INPUT EVENT

    searchInput.addEventListener(
        "input",
        function () {

            clearTimeout(searchTimer);

            const keyword = searchInput.value.trim();

            const version = ++searchVersion;

            results.replaceChildren();

            errorBox.textContent = "";

            if (keyword.length < 2) {
                return;
            }

            searchTimer = setTimeout(function () {

                searchUsers(keyword, version);

            }, 300);
        }
    );


    // SEARCH USERS FROM BACKEND

    async function searchUsers(keyword, version) {

        showMessage("Searching...");

        const params = new URLSearchParams();

        params.set("classroomId", classroomId);

        params.set("keyword", keyword);

        try {

            const response = await fetch(
                baseUrl + "/search?" + params.toString(),
                {
                    credentials: "same-origin"
                }
            );

            if (!response.ok) {

                throw new Error(
                    "Unable to search users."
                );
            }

            const users = await response.json();

            if (version !== searchVersion) {
                return;
            }

            results.replaceChildren();

            const availableUsers = users.filter(
                function (user) {

                    return !selectedUsers.has(
                        String(user.userId)
                    );
                }
            );

            if (availableUsers.length === 0) {

                showMessage("No users found.");

                return;
            }

            availableUsers.forEach(renderSearchResult);

        } catch (error) {

            if (version === searchVersion) {
                showMessage(error.message);
            }
        }
    }


    // RENDER SEARCH RESULT

    function renderSearchResult(user) {

        const row = document.createElement("div");

        row.className = "inv-result";

        const avatar = document.createElement("div");

        avatar.className = "inv-avatar";

        avatar.textContent =
            (user.fullName || "?")
            .charAt(0)
            .toUpperCase();

        const details = document.createElement("div");

        const name = document.createElement("div");

        name.className = "inv-user-name";

        name.textContent = user.fullName;

        const email = document.createElement("div");

        email.className = "inv-user-email";

        email.textContent = user.email;

        details.append(name, email);

        row.append(avatar, details);

        row.addEventListener("click", function () {

            selectedUsers.set(
                String(user.userId),
                user
            );

            searchVersion++;

            clearTimeout(searchTimer);

            searchInput.value = "";

            results.replaceChildren();

            renderSelectedUsers();

            searchInput.focus();
        });

        results.appendChild(row);
    }


    // RENDER SELECTED USER CHIPS

    function renderSelectedUsers() {

        chips.replaceChildren();

        selectedUsers.forEach(function (user, id) {

            const chip = document.createElement("div");

            chip.className = "inv-chip";

            const label = document.createElement("span");

            label.textContent = user.email;

            const removeButton =
                document.createElement("button");

            removeButton.type = "button";

            removeButton.textContent = "×";

            removeButton.setAttribute(
                "aria-label",
                "Remove " + user.email
            );

            removeButton.addEventListener(
                "click",
                function () {

                    selectedUsers.delete(id);

                    renderSelectedUsers();
                }
            );

            chip.append(label, removeButton);

            chips.appendChild(chip);
        });

        sendButton.disabled =
            sending || selectedUsers.size === 0;
    }


    // SEND INVITATIONS

    window.sendStudentInvitations = async function () {

        if (selectedUsers.size === 0 || sending) {
            return;
        }

        sending = true;

        sendButton.disabled = true;

        sendButton.textContent = "Inviting...";

        errorBox.textContent = "";

        const params = new URLSearchParams();

        params.append("classroomId", classroomId);

        selectedUsers.forEach(function (user, id) {

            params.append("studentIds", id);
        });

        try {

            const response = await fetch(
                baseUrl + "/send",
                {
                    method: "POST",
                    credentials: "same-origin",
                    headers: {
                        "Content-Type":
                            "application/x-www-form-urlencoded"
                    },
                    body: params.toString()
                }
            );

            const data = await response.json();

            if (!response.ok || !data.success) {

                throw new Error(
                    data.message || "Invitation failed."
                );
            }

            window.location.reload();

        } catch (error) {

            errorBox.textContent = error.message;

        } finally {

            sending = false;

            sendButton.textContent = "Invite";

            renderSelectedUsers();
        }
    };


    // SHOW SEARCH MESSAGE

    function showMessage(message) {

        results.replaceChildren();

        const div = document.createElement("div");

        div.className = "inv-message";

        div.textContent = message;

        results.appendChild(div);
    }


    // CLOSE ON OUTSIDE CLICK

    modal.addEventListener("click", function (event) {

        if (event.target === modal) {

            closeStudentInviteModal();
        }
    });


    // CLOSE WITH ESC KEY

    document.addEventListener(
        "keydown",
        function (event) {

            if (event.key === "Escape"
                && modal.style.display === "flex") {

                closeStudentInviteModal();
            }
        }
    );

})();
</script>