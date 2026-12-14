# PROJECT_PROGRESS.md — Google Classroom clone (E:\PFC100@\OJT_GoogleClassroom)

## Stack (must remain)
- Java 17, Spring MVC 5.3.39, Hibernate ORM 5.6.15.Final, JSP/JSTL, HTML/CSS/JS, Maven, MySQL, Eclipse, Tomcat 9 (javax). Plain-text passwords only (no BCrypt). Classroom-based roles (teacher via `classrooms.teacher_id`, members via `class_members`).

## Rules in effect
- Modify existing project directly; no new framework/project. Reuse layers. No fake/non-functional buttons presented as working. Ask separately before destructive DB ops / schema changes beyond approved non-destructive additions (user approved non-destructive schema additions for later phases; **unique constraint on `class_members(classroom_id,student_id)` requires duplicate inspection + separate approval before applying**). Do not claim runtime passed unless executed.

## Phase status
- **Phase 1:** Implemented previously; verify if regressions.
- **Phase 2:** Implemented previously; runtime not re-verified by me.
- **Phase 3 (Materials + upload):** Partial. Done: upload attachments + download (auth), edit/delete, topic + `published`, material details via `materialId`, attachment removal. Remaining: multiple external links model (single `fileUrl` only), scheduling, deeper validation/consistency polish.
- **Phase 4 (Stream/announcements/comments):** Partial. Done: announcements + class comments list/create/delete (teacher deletes announcement; owner/teacher delete comments). Remaining: edit announcements, attachments on announcements, private comments, moderation settings.
- **Phase 5 (Classwork/assignments):** Minimal. Done: `Assignment` CRUD (create/list/delete) in Classwork, assignment fields (title/desc/topic/due/maxPoints). Remaining: quizzes/questions, topics UI management, reuse post, richer assignment detail page.
- **Phase 6 (Submissions):** Minimal done. Done: `AssignmentSubmission` entity/repo, `SubmissionService` (student file submit/replace, list per assignment for teacher, grade+feedback), student submit UI in Classwork, teacher grading UI in Grades tab.
- **Phase 7 (Grading/gradebook):** Minimal done (inline grading in Grades tab per assignment with grade/feedback). No separate gradebook matrix/export beyond this view.
- **Phase 8 (Dashboards/calendar/todo/toreview/notifications/search/archive/profile/settings):** Not implemented.
- **Phase 9 (UI polish):** Ongoing.

## Completed (recorded)
- Phase 3/4/5/6/7 minimal code added this session (see log). No destructive DB ops; `class_members` unique constraint not applied.

## Pending / next
- Build in Eclipse/Maven (Tomcat 9), fix compile/JSP issues, smoke test submissions/grading.
- Continue Phase 5 gaps (quizzes/questions/topics/reuse, assignment detail page), Phase 8, Phase 9. Keep updating this file.

## Modified files log (append as work proceeds)
- Phase 3: attachment delete (`MaterialService.deleteAttachment`, controller endpoint, JSP remove buttons).
- Phase 4: `Announcement`/`AnnouncementComment` stack + Stream UI (posts/comments + delete rules).
- Phase 5: `Assignment` stack + Classwork create/list/delete + student submit UI.
- Phase 6/7: `AssignmentSubmission` entity/repo, `SubmissionService`/impl (`resolveDownload`), `SubmissionDTO`, `ClassroomController` submit/grade/download endpoints, Grades UI + Classwork submit panel + download links.

## Known errors / notes
- `mvn` not on PATH in this shell; no compile/JSP/Tomcat validation run. Hibernate `update` may add/alter tables (`assignment_submissions`, `assignments`, announcements/comments/materials/attachments as before). Verify manually; no destructive migrations.
- `class_members` unique constraint pending (duplicate inspection + separate approval required before applying).
- Many Phase 5/8/9 items remain (quizzes/questions/topics UI, reuse post, assignment detail page, dashboards/calendar/todo/toreview/notifications/search/archive/profile/settings extensions, full UI polish). This codebase work is **incremental** toward requirements, not fully complete.

## Testing status
- **Not Tested:** compile (Eclipse/Maven), JSP, runtime (Tomcat 9).

## Exact next tasks (resume here)
1. IDE build + fix compile/JSP errors; smoke test: material attachment remove, assignment create/submit/grade/download, announcements/comments.
2. Continue Phase 5 gaps (assignment detail view, quizzes/questions/topics management/reuse if in scope) then Phase 8–9. Keep `PROJECT_PROGRESS.md` updated after milestones.
