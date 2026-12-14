
<%@ page contentType="text/html;charset=UTF-8"
         language="java" %>

<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>

<%@ taglib prefix="fn"
    uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="ctx"
       value="${pageContext.request.contextPath}"/>

<c:set var="account"
       value="${sessionScope.loggedInUser}"/>

<style>
    .settings-page {
        max-width: 1000px;
        margin: 0 auto;
        color: #202124;
    }

    .settings-card {
        background: white;
        border: 1px solid #dadce0;
        border-radius: 12px;
        padding: 28px;
        margin-bottom: 24px;
    }

    .settings-card h2 {
        font-size: 28px;
        font-weight: 400;
        margin-bottom: 24px;
    }

    .settings-label {
        display: block;
        font-size: 14px;
        font-weight: 500;
        margin-bottom: 8px;
    }

    .settings-avatar {
        width: 64px;
        height: 64px;
        border-radius: 50%;
        background: #1967d2;
        color: white;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        object-fit: cover;
    }

    .settings-photo-row {
        display: flex;
        align-items: center;
        gap: 20px;
        flex-wrap: wrap;
        margin-bottom: 28px;
    }

    .settings-field {
        margin-bottom: 20px;
    }

    .settings-input {
        display: block;
        width: 100%;
        max-width: 480px;
        padding: 12px;
        border: 1px solid #dadce0;
        border-radius: 6px;
        font-size: 14px;
        outline: none;
    }

    .settings-input:focus {
        border-color: #0b57d0;
    }

    .settings-input[readonly] {
        background: #f1f3f4;
        color: #5f6368;
    }

    .settings-btn {
        background: #0b57d0;
        color: white;
        border: none;
        border-radius: 24px;
        padding: 10px 24px;
        cursor: pointer;
        font-size: 14px;
        font-weight: 500;
    }

    .settings-btn:hover {
        background: #0849ad;
    }

    .settings-description {
        color: #5f6368;
        font-size: 13px;
        line-height: 1.6;
        margin-top: 6px;
    }

    .settings-notification-row {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 20px;
    }

    .settings-switch {
        position: relative;
        width: 48px;
        height: 28px;
        flex-shrink: 0;
    }

    .settings-switch input {
        position: absolute;
        opacity: 0;
        width: 100%;
        height: 100%;
        cursor: pointer;
    }

    .settings-slider {
        display: block;
        width: 48px;
        height: 28px;
        background: #9aa0a6;
        border-radius: 30px;
        pointer-events: none;
    }

    .settings-slider:before {
        content: "";
        position: absolute;
        width: 20px;
        height: 20px;
        left: 4px;
        top: 4px;
        background: white;
        border-radius: 50%;
        transition: .2s;
    }

    .settings-switch input:checked + .settings-slider {
        background: #0b57d0;
    }

    .settings-switch input:checked
        + .settings-slider:before {
        transform: translateX(20px);
    }

    .settings-switch input:focus-visible
        + .settings-slider {
        outline: 2px solid #202124;
    }

    .settings-success {
        background: #e6f4ea;
        color: #137333;
        padding: 14px;
        border-radius: 8px;
        margin-bottom: 20px;
    }

    .settings-error {
        background: #fce8e6;
        color: #c5221f;
        padding: 14px;
        border-radius: 8px;
        margin-bottom: 20px;
    }
</style>

<div class="settings-page">

    <c:if test="${not empty param.success}">
        <div class="settings-success">
            Settings updated successfully.
        </div>
    </c:if>

    <c:if test="${not empty param.settingsError}">

        <div class="settings-error">

            <c:choose>

                <c:when test="${param.settingsError == 'mismatch'}">
                    Passwords do not match.
                </c:when>

                <c:when test="${param.settingsError == 'password'}">
                    Incorrect current password or invalid new password.
                </c:when>

                <c:when test="${param.settingsError == 'picture'}">
                    Please select a valid image under 5 MB.
                </c:when>

                <c:otherwise>
                    Invalid full name.
                </c:otherwise>

            </c:choose>

        </div>

    </c:if>

    <!-- Profile -->

    <section class="settings-card">

        <h2>Profile</h2>

        <label class="settings-label">
            Profile picture
        </label>

        <div class="settings-photo-row">

            <c:choose>

                <c:when test="${not empty account.profilePicture}">

                    <img id="savedSettingsAvatar" class="settings-avatar"
                         alt="Profile picture"
                         src="${ctx}/classroom/settings/picture?v=${account.profilePicture}">

                </c:when>

                <c:otherwise>

                    <div id="savedSettingsAvatar" class="settings-avatar">
                        <c:out value="${fn:substring(account.fullName,0,1)}"/>
                    </div>

                </c:otherwise>

            </c:choose>

            <img id="pendingSettingsAvatar" class="settings-avatar" alt="Unsaved preview" hidden style="display:none">

            <form method="post"
                  id="settingsPictureForm"
                  enctype="multipart/form-data"
                  action="${ctx}/classroom/settings/picture">

                <input type="file"
                       name="file"
                       accept="image/png,image/jpeg"
                       id="settingsPhoto"
                       hidden
                       onchange="previewSettingsPhoto()">

                <button type="button"
                        class="settings-btn"
                        onclick="document.getElementById('settingsPhoto').click()">
                    Change picture
                </button>

                <p class="settings-description">
                    JPG or PNG, maximum 5 MB.
                </p>
                <p id="settingsPhotoStatus" class="settings-description" role="status"></p>
                <button id="saveSettingsPhoto" type="submit" class="settings-btn" hidden>Save photo</button>
                <button id="cancelSettingsPhoto" type="button" class="settings-btn" hidden onclick="cancelSettingsPhoto()">Cancel</button>

            </form>

        </div>

        <form method="post"
              action="${ctx}/classroom/settings/profile">

            <div class="settings-field">

                <label class="settings-label">
                    Full name
                </label>

                <input type="text"
                       name="fullName"
                       class="settings-input"
                       value="${fn:escapeXml(account.fullName)}"
                       minlength="2"
                       maxlength="100"
                       required>

            </div>

            <div class="settings-field">

                <label class="settings-label">
                    Email address
                </label>

                <input type="email"
                       class="settings-input"
                       value="${fn:escapeXml(account.email)}"
                       readonly>

            </div>

            <button class="settings-btn" type="submit">
                Save changes
            </button>

        </form>

    </section>

    <!-- Change Password -->

    <section class="settings-card">

        <h2>Change password</h2>

        <form method="post"
              action="${ctx}/classroom/settings/password">

            <div class="settings-field">

                <label class="settings-label">
                    Current password
                </label>

                <input type="password"
                       name="currentPassword"
                       class="settings-input"
                       autocomplete="current-password"
                       required>

            </div>

            <div class="settings-field">

                <label class="settings-label">
                    New password
                </label>

                <input type="password"
                       name="newPassword"
                       pattern="(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,100}"
                       title="8–100 characters, one uppercase, one lowercase and one number"
                       class="settings-input"
                       autocomplete="new-password"
                       minlength="8"
                       maxlength="100"
                       required>

            </div>

            <div class="settings-field">

                <label class="settings-label">
                    Confirm new password
                </label>

                <input type="password"
                       name="confirmPassword"
                       class="settings-input"
                       autocomplete="new-password"
                       minlength="8"
                       maxlength="100"
                       required>

            </div>

            <p class="settings-description">Use 8–100 characters, including uppercase, lowercase and a number.</p>
            <button type="submit" class="settings-btn">
                Update password
            </button>

        </form>

    </section>

    <!-- Notifications -->

    <section class="settings-card">

        <h2>Notifications</h2>

        <form method="post"
              action="${ctx}/classroom/settings/notification">

            <div class="settings-notification-row">

                <div>

                    <strong>Allow notifications</strong>

                    <p class="settings-description">
                        Receive classroom, assignment
                        and grading updates.
                    </p>

                </div>

                <label class="settings-switch">

                    <input type="checkbox"
                           name="enabled"
                           value="true"
                           aria-label="Allow notifications"
                           ${account.notificationEnabled ? 'checked' : ''}
                           onchange="this.form.submit()">

                    <span class="settings-slider"></span>

                </label>

            </div>

        </form>

    </section>

</div>
<script>
(function () {
    let previewUrl = null;
    const input = document.getElementById('settingsPhoto');
    const saved = document.getElementById('savedSettingsAvatar');
    const preview = document.getElementById('pendingSettingsAvatar');
    const save = document.getElementById('saveSettingsPhoto');
    const cancel = document.getElementById('cancelSettingsPhoto');
    const status = document.getElementById('settingsPhotoStatus');
    function clearPreview() {
        if (previewUrl) URL.revokeObjectURL(previewUrl);
        previewUrl = null;
        preview.removeAttribute('src');
        preview.style.display = 'none';
        saved.style.display = '';
        save.hidden = true;
        cancel.hidden = true;
    }
    window.cancelSettingsPhoto = function () {
        input.value = '';
        clearPreview();
        status.textContent = '';
    };
    window.previewSettingsPhoto = function () {
        clearPreview();
        status.textContent = '';
        const file = input.files[0];
        if (!file) return;
        if (!['image/jpeg', 'image/png'].includes(file.type) || file.size > 5 * 1024 * 1024 || file.size === 0) {
            input.value = '';
            status.textContent = 'Choose a valid JPG or PNG image up to 5 MB.';
            return;
        }
        previewUrl = URL.createObjectURL(file);
        preview.src = previewUrl;
        preview.style.display = '';
        preview.hidden = false;
        saved.style.display = 'none';
        save.hidden = false;
        cancel.hidden = false;
        status.textContent = 'Preview only. Click Save photo to apply.';
    };
    document.getElementById('settingsPictureForm').addEventListener('submit', function (event) {
        if (!input.files.length || save.hidden) event.preventDefault();
    });
})();
</script>




