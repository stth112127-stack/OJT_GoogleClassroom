
<style>

    .gc-classroom {

        width: 100%;

        color: #202124;

    }

    /* Navigation Tabs */

    .gc-tabs {

        display: flex;

        align-items: center;

        gap: 4px;

        border-bottom: 1px solid #dadce0;

        margin-bottom: 24px;

        background: #fff;

    }

    .gc-tab {

        display: flex;

        justify-content: center;

        align-items: center;

        min-width: 110px;

        height: 48px;

        padding: 0 20px;

        text-decoration: none;

        color: #444746;

        font-size: 15px;

        font-weight: 500;

        border-bottom: 4px solid transparent;

    }

    .gc-tab:hover {

        background: #f1f3f4;

    }

    .gc-tab.active {

        color: #0b57d0;

        border-bottom-color: #0b57d0;

    }

    /* Classroom Banner */

    .gc-banner {

        position: relative;

        height: 210px;

        border-radius: 12px;

        background: linear-gradient(

            120deg,

            #fce8de,

            #f9cdb5

        );

        padding: 32px;

        display: flex;

        align-items: flex-end;

        overflow: hidden;

        margin-bottom: 24px;

    }

    .gc-banner-content {

        position: relative;

        z-index: 1;

        color: #503b30;

    }

    .gc-banner h1 {

        font-size: 36px;

        font-weight: 600;

        margin-bottom: 8px;

    }

    .gc-banner p {

        font-size: 18px;

    }

    .gc-banner-art {

        position: absolute;

        right: 50px;

        top: 15px;

        font-size: 125px;

        transform: rotate(-12deg);

        opacity: 0.85;

    }

    /* Stream Layout */

    .gc-stream-grid {

        display: grid;

        grid-template-columns: 220px minmax(0, 1fr);

        gap: 24px;

        align-items: start;

    }

    .gc-stream-left,

    .gc-stream-right {

        display: flex;

        flex-direction: column;

        gap: 16px;

        min-width: 0;

    }

    /* Cards */

    .gc-info-card {

        background: #ffffff;

        border: 1px solid #dadce0;

        border-radius: 12px;

        padding: 20px;

        margin-bottom: 4px;

    }

    .gc-info-card h3 {

        font-size: 16px;

        font-weight: 500;

        margin-bottom: 18px;

    }

    .gc-info-card p {

        font-size: 14px;

        line-height: 1.6;

        color: #5f6368;

    }

    .gc-class-code {

        font-size: 22px;

        color: #3c4043;

        font-weight: 500;

        margin-bottom: 12px;

        overflow-wrap: anywhere;

    }

    .gc-text-button {

        display: inline-block;

        background: none;

        border: none;

        color: #0b57d0;

        text-decoration: none;

        font-size: 14px;

        font-weight: 500;

        cursor: pointer;

        margin-top: 10px;

    }

    .gc-text-button:hover {

        text-decoration: underline;

    }

    /* Announcement */

    .gc-announcement-actions {

        display: flex;

        align-items: center;

        gap: 20px;

    }

    .gc-announcement-btn {

        background: #c2e7ff;

        color: #004b70;

        border: none;

        padding: 14px 24px;

        border-radius: 30px;

        font-size: 15px;

        font-weight: 500;

        cursor: pointer;

    }

    .gc-announcement-btn:hover {

        background: #acd9f5;

    }

    /* Notice */

    .gc-notice {

        position: relative;

        background: #d3e3fc;

        padding: 30px 24px;

        border-radius: 24px;

        color: #202124;

    }

    .gc-notice h2 {

        font-size: 24px;

        font-weight: 400;

        padding-right: 20px;

        line-height: 1.4;

        margin-bottom: 12px;

    }

    .gc-notice p {

        font-size: 14px;

        line-height: 1.6;

    }

    .gc-close-notice {

        position: absolute;

        right: 18px;

        top: 12px;

        background: none;

        border: none;

        font-size: 26px;

        color: #0b57d0;

        cursor: pointer;

    }

    /* Stream Post */

    .gc-empty-stream {

        display: flex;

        align-items: center;

        gap: 16px;

        padding: 20px;

        background: #eef3f9;

        border-radius: 12px;

    }

    .gc-post-icon {

        display: flex;

        align-items: center;

        justify-content: center;

        width: 44px;

        height: 44px;

        background: #ffdabf;

        border-radius: 50%;

        flex-shrink: 0;

        font-size: 20px;

    }

    .gc-empty-stream h3 {

        font-size: 15px;

        font-weight: 500;

        margin-bottom: 5px;

    }

    .gc-empty-stream p {

        font-size: 13px;

        color: #5f6368;

    }

    /* Primary Button */

    .gc-primary-btn {

        background: #0b57d0;

        color: #ffffff;

        padding: 12px 26px;

        border: none;

        border-radius: 28px;

        font-size: 15px;

        font-weight: 500;

        cursor: pointer;

    }

    .gc-primary-btn:hover {

        background: #0849b0;

    }

    .gc-primary-btn:disabled {

        background: #e0e3e7;

        color: #80868b;

        cursor: not-allowed;

    }

    /* Classwork */

    .gc-classwork {

        max-width: 1050px;

        margin: auto;

    }

    .gc-classwork-header {

        display: flex;

        justify-content: space-between;

        align-items: center;

        margin-bottom: 24px;

    }

    .gc-create-dropdown {

        position: relative;

    }

    .gc-create-menu {

        display: none;

        position: absolute;

        left: 0;

        top: 54px;

        width: 220px;

        background: #ffffff;

        border-radius: 8px;

        padding: 8px 0;

        box-shadow: 0 4px 12px rgba(0,0,0,0.18);

        z-index: 100;

    }

    .gc-create-menu a,

    .gc-create-menu button {

        display: block;

        text-align: left;

        width: 100%;

        padding: 14px 20px;

        font-size: 14px;

        border: none;

        background: #fff;

        color: #3c4043;

        text-decoration: none;

        cursor: pointer;

    }

    .gc-create-menu a:hover,

    .gc-create-menu button:hover {

        background: #f1f3f4;

    }

    .gc-create-menu button:disabled {

        color: #9aa0a6;

        cursor: not-allowed;

    }

    .gc-create-menu hr {

        border: none;

        border-top: 1px solid #dadce0;

        margin: 5px 0;

    }

    .gc-empty-classwork {

        text-align: center;

        padding: 70px 20px;

    }

    .gc-empty-icon {

        font-size: 70px;

        margin-bottom: 20px;

    }

    .gc-empty-classwork h2 {

        font-size: 24px;

        font-weight: 500;

        margin-bottom: 12px;

    }

    .gc-empty-classwork p {

        color: #5f6368;

        font-size: 14px;

    }

    /* Create Material */

    .gc-material-header {

        display: flex;

        align-items: center;

        gap: 20px;

        padding: 12px 0 24px;

        border-bottom: 1px solid #dadce0;

        margin-bottom: 24px;

    }

    .gc-material-header h2 {

        font-size: 22px;

        font-weight: 500;

        flex: 1;

    }

    .gc-material-close {

        font-size: 32px;

        color: #5f6368;

        text-decoration: none;

    }

    .gc-material-layout {

        display: grid;

        grid-template-columns: minmax(0, 1fr) 260px;

        gap: 24px;

        align-items: start;

    }

    .gc-material-main {

        display: flex;

        flex-direction: column;

        gap: 20px;

        min-width: 0;

    }

    .gc-material-settings {

        min-width: 0;

    }

    .gc-info-card label {

        display: block;

        color: #444746;

        font-size: 14px;

        font-weight: 500;

        margin-bottom: 8px;

    }

    .gc-input,

    .gc-textarea {

        width: 100%;

        background: #f1f3f4;

        border: none;

        border-bottom: 1px solid #80868b;

        border-radius: 5px 5px 0 0;

        padding: 16px;

        font-size: 15px;

        outline: none;

        margin-bottom: 20px;

    }

    .gc-input:focus,

    .gc-textarea:focus {

        border-bottom: 2px solid #0b57d0;

    }

    .gc-textarea {

        min-height: 150px;

        resize: vertical;

    }

    .gc-attachment-options {

        display: flex;

        flex-wrap: wrap;

        gap: 24px;

    }

    .gc-attach-item {

        display: flex;

        flex-direction: column;

        align-items: center;

        gap: 8px;

        color: #5f6368;

        font-size: 13px;

        cursor: pointer;

    }

    .gc-attach-item span {

        display: block;

        width: 48px;

        height: 48px;

        border: 1px solid #dadce0;

        border-radius: 50%;

        text-align: center;

        line-height: 46px;

        font-size: 22px;

    }

    .gc-attach-item label {

        cursor: pointer;

        text-align: center;

        font-size: 13px;

        margin-bottom: 0;

    }

    .gc-attach-item label span {

        margin-bottom: 8px;

    }

    .gc-muted {

        color: #5f6368;

        font-size: 13px;

        margin-top: 14px;

        line-height: 1.6;

    }

    .gc-form-actions {

        display: flex;

        align-items: center;

        justify-content: flex-end;

        gap: 15px;

    }

    /* People */

   .gc-people {
    width: 100%;
    max-width: none;
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

    .gc-people h2 {

        color: #0b57d0;

        font-size: 28px;

        font-weight: 400;

        border-bottom: 1px solid #0b57d0;

        padding-bottom: 12px;

        margin-bottom: 20px;

    }

    .gc-person-row {

        display: flex;

        align-items: center;

        gap: 16px;

        padding: 16px 0;

        margin-bottom: 30px;

        border-bottom: 1px solid #e0e0e0;

    }

    .gc-person-avatar {

        width: 36px;

        height: 36px;

        background: #1a73e8;

        color: #ffffff;

        border-radius: 50%;

        display: flex;

        align-items: center;

        justify-content: center;

    }

    .gc-ann-dialog {

    position: fixed;

    inset: 0;

    width: 720px;

    max-width: 94vw;

    max-height: 90vh;

    margin: auto;

    padding: 0;

    border: none;

    border-radius: 24px;

    background: #ffffff;

    color: #202124;

    overflow: auto;

    box-shadow: 0 12px 40px rgba(0,0,0,.24);

}

.gc-ann-dialog::backdrop {

    background: rgba(0,0,0,.42);

}

.gc-ann-header {

    padding: 22px 26px;

    display: flex;

    align-items: center;

    justify-content: space-between;

}

.gc-ann-body {

    padding: 24px;

}

.gc-ann-select-row {

    display: flex;

    gap: 14px;

    margin-bottom: 24px;

}

.gc-ann-editor {

    min-height: 180px;

    padding: 18px;

    background: #f1f3f4;

    outline: none;

}

.gc-editor-toolbar {

    display: flex;

    gap: 12px;

    padding: 12px;

    background: #f1f3f4;

}

.gc-ann-footer {

    display: flex;

    align-items: center;

    justify-content: space-between;

    padding: 20px 24px;

}

.gc-ann-dialog [hidden] {

    display: none !important;

}

    /* Responsive Layout */

    @media (max-width: 1050px) {

        .gc-material-layout {

            grid-template-columns: 1fr;

        }

        .gc-stream-grid {

            grid-template-columns: 200px minmax(0, 1fr);

            gap: 16px;

        }

    }

   @media (max-width: 900px) {

    .gc-stream-grid {

        grid-template-columns: 1fr;

    }

        .gc-tabs {

            overflow-x: auto;

        }

        .gc-tab {

            min-width: 90px;

            padding: 0 12px;

        }

        .gc-banner-art {

            font-size: 75px;

            right: 20px;

        }

        .gc-banner h1 {

            font-size: 28px;

        }

    }

    .gc-classroom, .gc-classroom * { box-sizing: border-box; }

    .gc-banner { height: 240px; }

    .gc-stream-grid { width: 100%; }

    .gc-stream-left .gc-info-card { padding: 18px; border-color: #c4c7c5; }

    .gc-class-code { font-size: 24px; font-weight: 400; }

    .gc-announcement-actions { flex-wrap: wrap; }

    .gc-announcement-btn { text-align: left; max-width: 100%; }

    .gc-settings summary { cursor: pointer; font-weight: 500; color: #444746; }

    .gc-settings[open] summary { margin-bottom: 12px; }

    .gc-settings .gc-input { padding: 10px; margin-bottom: 12px; }

    .gc-notice[hidden] { display: none; }

    .gc-stream-right .gc-info-card { overflow-wrap: anywhere; }

    @media (max-width: 900px) {

        .gc-banner { height: 190px; padding: 20px; }

        .gc-stream-grid { grid-template-columns: minmax(0, 1fr); }

    }

    /* =========================================

   GOOGLE CLASSROOM STREAM UI FIX

========================================= */

.gc-classroom,

.gc-classroom * {

    box-sizing: border-box;

}

.gc-classroom {

    width: 100%;

    min-width: 0;

    color: #202124;

    font-family: Arial, sans-serif;

}

.gc-classroom [hidden] {

    display: none !important;

}

/* Navigation Tabs */

.gc-tabs {

    display: flex;

    align-items: center;

    position: sticky;

    top: 64px;

    z-index: 50;

    gap: 4px;

    background: #ffffff;

    border-bottom: 1px solid #c4c7c5;

    padding: 0 24px;

    margin-bottom: 26px;

}

.gc-tab {

    display: flex;

    justify-content: center;

    align-items: center;

    min-width: 100px;

    height: 50px;

    padding: 0 24px;

    text-decoration: none;

    color: #444746;

    font-size: 15px;

    font-weight: 500;

    border-bottom: 4px solid transparent;

}

.gc-tab:hover {

    background: #f1f3f4;

}

.gc-tab.active {

    color: #0b57d0;

    border-bottom-color: #0b57d0;

}

/* Classroom Banner */

.gc-banner {

    position: relative;

    width: 100%;

    height: 250px;

    border-radius: 14px;

    background-color: #fbe7de;

    background-image:

        url("${pageContext.request.contextPath}/resources/images/classroom-banner.svg");

    background-size: cover;

    background-position: center;

    background-repeat: no-repeat;

    padding: 26px;

    display: flex;

    align-items: flex-start;

    overflow: hidden;

    margin-bottom: 26px;

}

.gc-banner-content {

    position: relative;

    z-index: 1;

    color: #202124;

    max-width: 55%;

}

.gc-banner h1 {

    font-size: 38px;

    font-weight: 400;

    line-height: 1.2;

    margin: 0 0 12px;

    overflow-wrap: anywhere;

}

.gc-banner p {

    font-size: 23px;

    font-weight: 400;

    margin: 0;

}

/* Hide old emoji banner */

.gc-banner-art {

    display: none;

}

/* Banner Buttons */

.gc-banner-buttons {

    position: absolute;

    right: 18px;

    bottom: 16px;

    display: flex;

    align-items: center;

    gap: 10px;

}

.gc-circle-btn {

    width: 42px;

    height: 42px;

    display: flex;

    align-items: center;

    justify-content: center;

    border: none;

    border-radius: 50%;

    background: rgba(255, 255, 255, 0.85);

    color: #444746;

    font-size: 22px;

    cursor: pointer;

}

.gc-circle-btn:hover {

    background: #ffffff;

}

/* =========================================

   STREAM TWO COLUMN LAYOUT

========================================= */

.gc-stream-grid {

    display: grid;

    grid-template-columns: 205px minmax(0, 1fr);

    gap: 24px;

    align-items: start;

    width: 100%;

    margin: 0;

}

.gc-stream-left,

.gc-stream-right {

    display: flex;

    flex-direction: column;

    gap: 18px;

    min-width: 0;

    width: 100%;

}

/* =========================================

   CLASS CODE AND UPCOMING CARDS

========================================= */

.gc-info-card {

    background: #ffffff;

    border: 1px solid #c4c7c5;

    border-radius: 12px;

    padding: 18px;

    margin: 0;

}

.gc-stream-left .gc-info-card {

    padding: 18px;

    border-color: #c4c7c5;

    min-height: 115px;

}

.gc-info-card h3 {

    font-size: 17px;

    font-weight: 500;

    color: #202124;

    margin: 0 0 18px;

}

.gc-info-card p {

    font-size: 13px;

    line-height: 1.6;

    color: #3c4043;

    margin: 0;

}

.gc-card-heading {

    display: flex;

    align-items: center;

    justify-content: space-between;

    margin-bottom: 18px;

}

.gc-card-heading h3 {

    margin: 0;

}

.gc-class-code {

    font-size: 23px;

    font-weight: 400;

    color: #444746;

    line-height: 1.5;

    margin: 0;

    overflow-wrap: anywhere;

}

.gc-code-row {

    display: flex;

    align-items: center;

    gap: 10px;

}

.gc-icon-button,

.gc-expand-btn {

    background: transparent;

    border: none;

    padding: 5px;

    color: #444746;

    font-size: 22px;

    cursor: pointer;

}

.gc-expand-btn {

    color: #0b57d0;

}

/* Class Code Dropdown */

.gc-code-dropdown {

    position: relative;

}

.gc-code-menu {

    display: none;

    position: absolute;

    top: 35px;

    right: 0;

    width: 180px;

    background: #ffffff;

    border-radius: 8px;

    box-shadow: 0 4px 14px rgba(0, 0, 0, 0.18);

    padding: 8px 0;

    z-index: 60;

}

.gc-code-menu.open {

    display: block;

}

.gc-code-menu button {

    display: block;

    width: 100%;

    border: none;

    background: transparent;

    padding: 12px 16px;

    text-align: left;

    font-size: 14px;

    cursor: pointer;

}

.gc-code-menu button:hover {

    background: #f1f3f4;

}

/* Upcoming */

.gc-upcoming-card {

    min-height: 125px;

}

.gc-upcoming-item {

    padding: 10px 0;

    border-bottom: 1px solid #eeeeee;

}

.gc-upcoming-item a {

    display: block;

    color: #0b57d0;

    text-decoration: none;

    font-size: 14px;

}

.gc-upcoming-item small {

    display: block;

    color: #5f6368;

    font-size: 12px;

    margin-top: 5px;

}

.gc-view-all {

    display: flex;

    justify-content: flex-end;

    margin-top: 12px;

}

/* =========================================

   ANNOUNCEMENT AND REPOST

========================================= */

.gc-announcement-actions {

    display: flex;

    align-items: center;

    flex-wrap: wrap;

    gap: 20px;

    margin-bottom: 2px;

}

.gc-announcement-btn {

    display: inline-flex;

    align-items: center;

    justify-content: center;

    gap: 10px;

    background: #c2e7ff;

    color: #004a77;

    border: none;

    padding: 13px 20px;

    border-radius: 30px;

    font-size: 15px;

    font-weight: 500;

    cursor: pointer;

    max-width: 100%;

}

.gc-announcement-btn:hover {

    background: #acd9f5;

}

.gc-repost-btn {

    display: inline-flex;

    align-items: center;

    gap: 8px;

    background: transparent;

    border: none;

    color: #0b57d0;

    font-size: 15px;

    font-weight: 500;

    padding: 12px;

    border-radius: 24px;

    cursor: pointer;

}

.gc-repost-btn:hover {

    background: #e8f0fe;

}

/* =========================================

   BLUE STREAM NOTICE

========================================= */

.gc-notice {

    position: relative;

    background: #d3e3fd;

    padding: 26px;

    border-radius: 28px;

    color: #202124;

    width: 100%;

}

.gc-notice h2 {

    font-size: 25px;

    font-weight: 400;

    line-height: 1.4;

    margin: 0 22px 10px 0;

}

.gc-notice p {

    font-size: 15px;

    line-height: 1.6;

    margin: 0;

    color: #202124;

}

.gc-close-notice {

    position: absolute;

    right: 16px;

    top: 12px;

    background: transparent;

    border: none;

    font-size: 28px;

    color: #0b57d0;

    cursor: pointer;

}

.gc-notice-actions {

    display: flex;

    justify-content: flex-end;

    align-items: center;

    flex-wrap: wrap;

    gap: 24px;

    margin-top: 12px;

}

.gc-text-button {

    display: inline-block;

    background: transparent;

    border: none;

    border-radius: 24px;

    color: #0b57d0;

    text-decoration: none;

    font-size: 14px;

    font-weight: 500;

    padding: 8px 12px;

    margin: 0;

    cursor: pointer;

}

.gc-text-button:hover {

    background: #e8f0fe;

    text-decoration: none;

}

/* =========================================

   STREAM FEED

========================================= */

.gc-stream-feed {

    display: flex;

    flex-direction: column;

    gap: 18px;

    width: 100%;

}

.gc-empty-stream,

.gc-feed-item {

    display: flex;

    align-items: center;

    gap: 16px;

    padding: 18px 24px;

    background: #eef3f9;

    border-radius: 12px;

    width: 100%;

}

.gc-feed-item:hover {

    background: #e5edf6;

}

.gc-post-icon {

    display: flex;

    align-items: center;

    justify-content: center;

    width: 42px;

    height: 42px;

    background: #ffdabf;

    color: #a84c00;

    border-radius: 50%;

    flex-shrink: 0;

    font-size: 21px;

}

.gc-assignment-icon {

    background: #ffdabf;

    color: #a84c00;

}

.gc-material-icon {

    background: #d3e3fd;

    color: #0b57d0;

}

.gc-feed-body {

    flex: 1;

    min-width: 0;

    color: #202124;

    text-decoration: none;

    overflow-wrap: anywhere;

}

.gc-feed-body strong,

.gc-empty-stream h3 {

    display: block;

    font-size: 15px;

    font-weight: 500;

    margin: 0 0 5px;

}

.gc-feed-body small,

.gc-empty-stream p {

    display: block;

    font-size: 13px;

    color: #5f6368;

    margin: 0;

}

.gc-expanded-content {

    margin-top: 12px;

    font-size: 14px;

    line-height: 1.6;

    white-space: pre-wrap;

}

/* =========================================

   ANNOUNCEMENT POSTS

========================================= */

.gc-announcement-post {

    background: #ffffff;

    border: 1px solid #dadce0;

    border-radius: 12px;

    padding: 20px;

}

.gc-post-header {

    display: flex;

    align-items: center;

    gap: 12px;

}

.gc-post-avatar {

    width: 42px;

    height: 42px;

    border-radius: 50%;

    background: #d3e3fd;

    display: flex;

    align-items: center;

    justify-content: center;

    flex-shrink: 0;

}

.gc-post-author {

    flex: 1;

    min-width: 0;

}

.gc-post-author strong {

    font-size: 14px;

    font-weight: 500;

}

.gc-post-author small {

    display: block;

    font-size: 12px;

    color: #5f6368;

    margin-top: 5px;

}

.gc-post-content {

    padding: 20px 0;

    font-size: 14px;

    line-height: 1.7;

    white-space: pre-wrap;

    overflow-wrap: anywhere;

}

/* Three Dot Menu */

.gc-post-menu {

    position: relative;

}

.gc-post-menu summary {

    list-style: none;

    cursor: pointer;

    font-size: 24px;

    color: #444746;

    padding: 5px 8px;

}

.gc-post-menu summary::-webkit-details-marker {

    display: none;

}

.gc-post-menu-content {

    position: absolute;

    top: 35px;

    right: 0;

    min-width: 150px;

    background: #ffffff;

    border-radius: 8px;

    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.18);

    padding: 6px 0;

    z-index: 20;

}

.gc-post-menu-content button {

    display: block;

    width: 100%;

    padding: 12px 18px;

    border: none;

    background: transparent;

    text-align: left;

    cursor: pointer;

}

.gc-post-menu-content button:hover {

    background: #f1f3f4;

}

/* =========================================

   COMMENTS

========================================= */

.gc-comments {

    border-top: 1px solid #dadce0;

    padding-top: 16px;

}

.gc-comment-row {

    display: flex;

    align-items: flex-start;

    gap: 12px;

    margin-bottom: 15px;

}

.gc-comment-avatar {

    width: 32px;

    height: 32px;

    background: #d3e3fd;

    border-radius: 50%;

    display: flex;

    align-items: center;

    justify-content: center;

    flex-shrink: 0;

}

.gc-comment-body {

    flex: 1;

    min-width: 0;

}

.gc-comment-body strong {

    font-size: 13px;

    font-weight: 500;

}

.gc-comment-body p {

    font-size: 13px;

    line-height: 1.6;

    margin: 5px 0;

    overflow-wrap: anywhere;

}

.gc-comment-form {

    display: flex;

    align-items: center;

    gap: 10px;

}

.gc-comment-form input {

    flex: 1;

    min-width: 0;

    border: 1px solid #dadce0;

    border-radius: 30px;

    padding: 12px 16px;

    outline: none;

    font-size: 14px;

}

.gc-comment-form input:focus {

    border-color: #0b57d0;

}

.gc-comment-form button {

    background: transparent;

    border: none;

    color: #0b57d0;

    font-size: 22px;

    cursor: pointer;

}

/* =========================================

   MODAL AND SETTINGS

========================================= */

.gc-dialog {

    width: min(520px, 92vw);

    max-height: 85vh;

    overflow-y: auto;

    border: none;

    border-radius: 24px;

    background: #ffffff;

    color: #202124;

    padding: 28px;

    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);

}

.gc-dialog::backdrop {

    background: rgba(0, 0, 0, 0.4);

}

.gc-dialog h2 {

    font-size: 24px;

    font-weight: 400;

    margin: 0 0 24px;

}

.gc-dialog p {

    font-size: 14px;

    line-height: 1.7;

}

.gc-dialog label {

    display: block;

    font-size: 14px;

    margin-bottom: 8px;

}

.gc-dialog-actions {

    display: flex;

    justify-content: flex-end;

    align-items: center;

    gap: 12px;

    margin-top: 20px;

}

.gc-large-code {

    font-size: clamp(32px, 6vw, 60px);

    color: #0b57d0;

    text-align: center;

    padding: 30px 0;

    overflow-wrap: anywhere;

}

.gc-repost-item {

    display: block;

    width: 100%;

    padding: 16px;

    border: 1px solid #dadce0;

    border-radius: 10px;

    background: #ffffff;

    text-align: left;

    margin-bottom: 12px;

    cursor: pointer;

}

.gc-repost-item:hover {

    background: #eef3f9;

}

.gc-repost-content {

    display: block;

    white-space: pre-wrap;

    overflow-wrap: anywhere;

}

.gc-repost-item small {

    display: block;

    color: #5f6368;

    margin-top: 8px;

}

.gc-danger-btn {

    background: transparent;

    border: none;

    color: #d93025;

    font-size: 13px;

    cursor: pointer;

    padding: 8px 0;

}

/* =========================================

   FORM FIX

========================================= */

.gc-input,

.gc-textarea {

    box-sizing: border-box;

    width: 100%;

    font-family: inherit;

    border-bottom: 2px solid #80868b;

}

.gc-input:focus,

.gc-textarea:focus {

    border-bottom-color: #0b57d0;

}

.gc-stream-right .gc-info-card {

    overflow-wrap: anywhere;

}

/* =========================================

   RESPONSIVE DESIGN

========================================= */

@media (max-width: 1100px) {

    .gc-stream-grid {

        grid-template-columns: 185px minmax(0, 1fr);

        gap: 18px;

    }

    .gc-notice h2 {

        font-size: 22px;

    }

}

@media (max-width: 900px) {

    .gc-stream-grid {

        grid-template-columns: minmax(0, 1fr);

    }

    .gc-stream-left {

        display: grid;

        grid-template-columns: repeat(2, minmax(0, 1fr));

    }

    .gc-banner {

        height: 200px;

        padding: 20px;

    }

    .gc-banner h1 {

        font-size: 30px;

    }

    .gc-banner p {

        font-size: 18px;

    }

    .gc-tabs {

        overflow-x: auto;

        padding: 0 8px;

    }

    .gc-tab {

        min-width: 90px;

        padding: 0 12px;

    }

    .gc-material-layout {

        grid-template-columns: 1fr;

    }

}

@media (max-width: 550px) {

    .gc-stream-left {

        grid-template-columns: 1fr;

    }

    .gc-banner {

        height: 170px;

        padding: 18px;

    }

    .gc-banner h1 {

        font-size: 26px;

    }

    .gc-notice {

        padding: 20px;

        border-radius: 20px;

    }

    .gc-notice h2 {

        font-size: 20px;

    }

    .gc-feed-item,

    .gc-empty-stream {

        padding: 14px;

        gap: 12px;

    }

    .gc-announcement-actions {

        gap: 8px;

    }

    .gc-notice-actions {

        gap: 8px;

    }

}



/* Announcement modal: final scoped UI overrides */

.gc-ann-dialog { width: 720px; max-width: 94vw; max-height: 90vh; padding: 0; border: 0; border-radius: 24px; background: #fff; color: #202124; }

.gc-ann-dialog, .gc-ann-dialog * { box-sizing: border-box; font-family: Roboto, Arial, sans-serif; }

.gc-ann-dialog::backdrop { background: rgba(0,0,0,.42); }

.gc-ann-dialog .gc-ann-header { padding: 24px 24px 8px; display: flex; align-items: center; justify-content: space-between; }

.gc-ann-dialog .gc-ann-header h2, .gc-ann-dialog .gc-ann-header h3 { font-size: 24px; font-weight: 400; margin: 0; }

.gc-ann-dialog button { font: inherit; cursor: pointer; border: 0; background: transparent; color: #444746; }

.gc-ann-dialog .gc-ann-header button { width: 40px; height: 40px; border-radius: 50%; font-size: 24px; }

.gc-ann-dialog .gc-ann-header button:hover { background: #f1f3f4; }

.gc-ann-dialog .gc-ann-body { padding: 20px 24px 12px; }

.gc-ann-dialog .gc-ann-body label { font-size: 14px; color: #444746; }

.gc-ann-dialog .gc-ann-select-row { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; margin: 8px 0 24px; }

.gc-ann-dialog select { min-width: 180px; max-width: 100%; height: 46px; padding: 0 14px; border: 1px solid #747775; border-radius: 8px; background: #fff; color: #202124; font-size: 14px; cursor: pointer; }

.gc-ann-dialog .gc-recipient-button, .gc-ann-dialog .gc-ann-select-row button { min-height: 42px; padding: 10px 18px; border: 1px solid #747775; border-radius: 24px; color: #0b57d0; background: #fff; font-size: 14px; font-weight: 500; }

.gc-ann-dialog .gc-recipient-button:hover, .gc-ann-dialog .gc-ann-select-row button:hover { background: #edf3fc; }

.gc-ann-dialog .gc-recipient-menu { background: #fff; border: 1px solid #dadce0; border-radius: 12px; padding: 8px; min-width: 220px; max-height: 260px; overflow-y: auto; box-shadow: 0 4px 16px #0002; z-index: 20; }

.gc-ann-dialog .gc-recipient-menu label { display: flex; align-items: center; gap: 12px; padding: 10px; cursor: pointer; }

.gc-ann-dialog input[type="checkbox"] { accent-color: #0b57d0; width: 18px; height: 18px; }

.gc-ann-dialog .gc-editor-wrapper { background: #f0f4f9; border-radius: 10px 10px 0 0; border-bottom: 1px solid #747775; overflow: hidden; }

.gc-ann-dialog .gc-ann-editor { min-height: 160px; max-height: 300px; overflow-y: auto; padding: 16px; background: #f0f4f9; border-radius: 10px 10px 0 0; outline: none; font-size: 14px; line-height: 1.7; overflow-wrap: anywhere; }

.gc-ann-dialog .gc-ann-editor:empty::before { content: "Announce something to your class"; color: #5f6368; pointer-events: none; }

.gc-ann-dialog .gc-editor-toolbar { display: flex; align-items: center; gap: 4px; padding: 6px 12px; background: #f0f4f9; border-bottom: 1px solid #747775; }

.gc-ann-dialog .gc-editor-toolbar button { width: 36px; height: 36px; border: 0; border-radius: 6px; background: transparent; font-size: 18px; display: inline-flex; align-items: center; justify-content: center; }

.gc-ann-dialog .gc-editor-toolbar button:hover { background: #dce3eb; }

.gc-ann-dialog .gc-editor-toolbar button.active, .gc-ann-dialog .gc-editor-toolbar button[aria-pressed="true"] { background: #c2e7ff; }

.gc-ann-dialog .gc-ann-editor ul, .gc-ann-rendered ul { padding-left: 24px; list-style: disc; }

.gc-ann-dialog .gc-ann-editor ol, .gc-ann-rendered ol { padding-left: 24px; list-style: decimal; }

.gc-ann-dialog input[type="url"], .gc-ann-dialog input[type="text"] { width: 100%; min-height: 44px; padding: 12px; border: 1px solid #747775; border-radius: 8px; font-size: 14px; }

.gc-ann-dialog .gc-ann-footer { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 16px 24px 24px; }

.gc-ann-dialog .gc-ann-footer button { min-height: 40px; padding: 10px 18px; border-radius: 24px; color: #0b57d0; font-size: 14px; font-weight: 500; }

.gc-ann-dialog .gc-ann-footer button:hover { background: #edf3fc; }

.gc-ann-dialog .gc-ann-post, .gc-ann-dialog button[type="submit"] { min-width: 84px; min-height: 40px; padding: 10px 24px; border: 0; border-radius: 24px; background: #0b57d0; color: #fff; }

.gc-ann-dialog .gc-ann-post:hover, .gc-ann-dialog button[type="submit"]:hover { background: #0849ad; }

.gc-ann-dialog button:disabled { background: #e3e3e3; color: #747775; cursor: not-allowed; }

.gc-ann-dialog :is(button,select,input):focus-visible { outline: 2px solid #0b57d0; outline-offset: 2px; }

.gc-ann-dialog [hidden] { display: none !important; }

.gc-ann-rendered { font-size: 14px; line-height: 1.7; white-space: normal; overflow-wrap: anywhere; }

.gc-ann-rendered p { margin: 0 0 8px; }

@media (max-width: 600px) { .gc-ann-dialog { width: 95vw; border-radius: 16px; } .gc-ann-dialog .gc-ann-header, .gc-ann-dialog .gc-ann-body, .gc-ann-dialog .gc-ann-footer { padding: 16px; } .gc-ann-dialog select { min-width: 140px; } }




/* Classwork-only layout; leave Stream, People and Material unchanged. */
.gc-classroom .gc-classwork { width:100%; max-width:none; margin:0; min-width:0; }
.gc-classwork .gc-classwork-header { margin-bottom:20px; }
.gc-classwork .gc-topic-toolbar { margin-bottom:20px; }
.gc-classwork .gc-topic-filter { border-radius:10px; }
.gc-classwork .gc-create-menu { border:1px solid #e0e5ed; border-radius:12px; }

</style>




