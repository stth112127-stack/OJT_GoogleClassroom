<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <title><c:out value="${classwork.title}"/> - Classroom</title>

    <style>

        * { box-sizing: border-box; }

        body { margin: 0; font-family: 'Segoe UI', Roboto, Arial, sans-serif; background: #f8f9fa; color: #3c4043; }

        .cw-shell { max-width: 980px; margin: 0 auto; padding: 24px 16px 80px; }

        .cw-top { display: flex; align-items: center; gap: 12px; margin-bottom: 18px; flex-wrap: wrap; }

        .cw-top a { color: #0b57d0; text-decoration: none; font-size: 14px; }

        .cw-card { background: #fff; border: 1px solid #dadce0; border-radius: 12px; padding: 22px; margin-bottom: 18px; }

        .cw-head { display: flex; gap: 16px; align-items: flex-start; }

        .cw-icon { width: 46px; height: 46px; border-radius: 50%; background: #e8f0fe; color: #1967d2; display: flex; align-items: center; justify-content: center; font-size: 22px; flex-shrink: 0; }

        .cw-title { margin: 0; font-size: 24px; font-weight: 500; color: #202124; overflow-wrap: anywhere; }

        .cw-meta { color: #5f6368; font-size: 13px; margin-top: 6px; }

        .cw-desc { margin-top: 16px; line-height: 1.55; overflow-wrap: anywhere; }

        .cw-section { margin-top: 20px; padding-top: 16px; border-top: 1px solid #e0e0e0; }

        .cw-section h3 { margin: 0 0 10px; font-size: 16px; font-weight: 500; }

        .cw-input, .cw-textarea { width: 100%; padding: 10px; border: 1px solid #747775; border-radius: 6px; font: inherit; background: #fff; }

        .cw-textarea { min-height: 90px; }

        label.cw-label { display: block; font-size: 12px; color: #5f6368; margin-top: 10px; }

        .cw-btn { display: inline-flex; align-items: center; gap: 6px; padding: 9px 18px; border-radius: 20px; border: 1px solid #dadce0; background: #fff; color: #0b57d0; font-weight: 500; cursor: pointer; font-size: 14px; text-decoration: none; }

        .cw-btn.primary { background: #0b57d0; border-color: #0b57d0; color: #fff; }

        .cw-btn.danger { color: #c5221f; }

        .cw-btn:hover { filter: brightness(0.97); }

        .cw-row { display: flex; gap: 10px; flex-wrap: wrap; align-items: flex-end; margin-top: 10px; }

        .cw-row > * { flex: 0 0 auto; }

        .cw-row .grow { flex: 1 1 200px; }

        .cw-badge { font-size: 11px; padding: 2px 8px; border-radius: 10px; background: #f1f3f4; color: #5f6368; }

        .cw-badge.draft { background: #fef7e0; color: #b06000; }

        .cw-badge.scheduled { background: #e8f0fe; color: #1967d2; }

        .cw-badge.good { background: #e6f4ea; color: #137333; }

        .cw-badge.bad { background: #fce8e6; color: #c5221f; }

        .cw-list-item { border: 1px solid #e0e0e0; border-radius: 10px; padding: 14px; margin-top: 12px; background: #fff; }

        .cw-muted { color: #5f6368; font-size: 13px; }

        .cw-error { background: #fce8e6; color: #c5221f; padding: 12px 16px; border-radius: 8px; margin-bottom: 14px; }

        .cw-ok { background: #e6f4ea; color: #137333; padding: 12px 16px; border-radius: 8px; margin-bottom: 14px; }

        .cw-question { border: 1px solid #dadce0; border-radius: 10px; padding: 16px; margin-top: 14px; }

        .cw-option { display: flex; gap: 8px; align-items: flex-start; padding: 6px 0; }

        .cw-comment { border-top: 1px solid #e0e0e0; padding: 12px 0; }

        .cw-comment:first-child { border-top: 0; }

        .cw-comment-head { display: flex; gap: 8px; align-items: baseline; flex-wrap: wrap; }

        .cw-comment-author { font-weight: 500; color: #202124; }

        .cw-comment-time { color: #80868b; font-size: 12px; }

        .cw-comment-body { margin-top: 4px; white-space: pre-wrap; overflow-wrap: anywhere; }

        .cw-answer { border: 1px dashed #dadce0; border-radius: 8px; padding: 10px; margin-top: 8px; }

        .cw-grid-2 { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 12px; }

        @media (max-width: 640px) { .cw-card { padding: 16px; } .cw-title { font-size: 20px; } }

    
body{background:white}.cw-shell{max-width:1100px;margin:64px auto 0 260px;padding:24px 32px 80px}.cw-card{border-radius:8px;box-shadow:none}.cw-header{position:fixed;top:0;left:0;right:0;height:64px;background:white;border-bottom:1px solid #dadce0;display:flex;align-items:center;gap:20px;padding:0 24px;z-index:100}.cw-header a,.cw-sidebar a{color:#3c4043;text-decoration:none}.cw-sidebar{position:fixed;top:64px;bottom:0;left:0;width:240px;border-right:1px solid #dadce0;background:white;padding:16px 12px;z-index:90}.cw-sidebar a{display:block;padding:14px;border-radius:0 28px 28px 0}.cw-sidebar a:hover,.cw-sidebar .selected{background:#e8f0fe}.cw-tabs{display:flex;justify-content:center;border-bottom:1px solid #dadce0;margin-bottom:24px}.cw-tabs a{padding:16px 28px;color:#5f6368;text-decoration:none;font-weight:500}.cw-tabs a.active{color:#1967d2;border-bottom:3px solid #1967d2}.cw-review{display:grid;grid-template-columns:280px minmax(0,1fr);gap:24px}.cw-roster{border-right:1px solid #dadce0;padding-right:16px}.cw-person{display:flex;align-items:center;gap:12px;width:100%;border:0;border-bottom:1px solid #eee;background:white;padding:16px 8px;text-align:left;cursor:pointer}.cw-person.active{background:#e8f0fe}.cw-avatar{background:#e8f0fe;color:#1967d2;border-radius:50%;width:36px;height:36px;display:grid;place-items:center;flex-shrink:0}.cw-counts{display:flex;gap:32px;margin:20px 0}.cw-counts strong{display:block;font-size:32px;font-weight:400}.cw-preview{border:1px solid #dadce0;border-radius:8px;padding:20px}.cw-preview[hidden]{display:none}.cw-menu{margin-left:auto;position:relative}.cw-menu summary{cursor:pointer;list-style:none;font-size:24px}.cw-menu div{position:absolute;right:0;background:white;border:1px solid #dadce0;box-shadow:0 3px 12px #0002;padding:12px;min-width:150px;z-index:10}.cw-menu button{display:block;border:0;background:white;padding:10px;cursor:pointer;width:100%;text-align:left}.cw-student-grid{display:grid;grid-template-columns:minmax(0,1fr) 320px;gap:24px;align-items:start}.cw-student-grid #comments{grid-column:1;grid-row:2}.cw-student-grid .cw-work-card{grid-column:2;grid-row:1 / span 2}.cw-work-card .cw-btn{width:100%;justify-content:center}.cw-shell.sidebar-closed{margin-left:auto}.cw-sidebar[hidden]{display:none}@media(max-width:900px){.cw-sidebar{display:none}.cw-shell{margin-left:0;padding:16px}.cw-review,.cw-student-grid{grid-template-columns:1fr}.cw-student-grid #comments,.cw-student-grid .cw-work-card{grid-column:auto;grid-row:auto}.cw-roster{border:0}}

body{background:#f7f8fa;color:#202124}.cw-header{height:76px;background:#f7f8fa;border:0;font-size:22px}.cw-header .cw-btn{border:0;background:transparent;font-size:23px;color:#444}.cw-sidebar{top:76px;width:300px;background:#f7f8fa;border:0;padding:12px 14px}.cw-sidebar a{padding:16px 20px;border-radius:32px;font-size:16px}.cw-sidebar .selected{background:#c2e7ff;color:#001d35}.cw-shell{max-width:none;margin:76px 0 0 300px;padding:0 0 60px;background:white;min-height:calc(100vh - 76px);border-radius:24px 0 0 0}.cw-top{display:none}.cw-tabs{justify-content:flex-start;padding-left:26px;margin:0;height:56px;align-items:stretch}.cw-tabs a{padding:18px 26px}.cw-tabs a.active{border-bottom:4px solid #0b57d0}.cw-card{border:0;border-radius:0;padding:28px;margin:0}.cw-title{font-size:34px;font-weight:400}.cw-icon{background:#fce0c9;color:#a34c00}.cw-meta{font-size:15px;line-height:1.8}.cw-desc{border-top:1px solid #dadce0;padding-top:26px;margin-top:22px}.cw-review{grid-template-columns:minmax(260px,47%) minmax(0,1fr);gap:0;border-top:1px solid #dadce0;min-height:65vh}.cw-roster{padding:22px 0;border-right:1px solid #dadce0}.cw-roster h3,.cw-roster select{margin:0 24px 22px;width:calc(100% - 48px)}.cw-person{padding:18px 24px;border-top:1px solid #dadce0;border-bottom:0}.cw-person small{color:#5f6368}.cw-person.active{background:#e8f0fe}.cw-review section{padding:26px}.cw-counts{gap:0}.cw-counts span{padding:0 20px;border-right:1px solid #dadce0}.cw-counts span:first-child{padding-left:0}.cw-counts strong{font-size:34px}.cw-preview{background:#f7f8fa;border:0;border-radius:4px}.cw-review-toolbar{padding:12px 26px;border-bottom:1px solid #dadce0;display:flex;gap:18px;align-items:center}.cw-review-toolbar span{background:#e3e8ef;padding:14px 20px;border-radius:4px}.cw-menu{position:absolute;right:28px;top:28px}.cw-card:has(>.cw-head){position:relative}.cw-student-grid{padding:24px;gap:24px}.cw-work-card{border:1px solid #dadce0;border-radius:12px;box-shadow:0 2px 5px #0001}.cw-shell.sidebar-closed{margin-left:0}@media(max-width:900px){.cw-shell{margin-left:0}.cw-review{grid-template-columns:1fr}.cw-sidebar{display:none}.cw-title{font-size:26px}}

.cw-sidebar a{display:flex;align-items:center;gap:16px}.cw-sidebar small{display:block;font-size:12px}.cw-sidebar details{margin:20px 0}.cw-sidebar summary{padding:14px 20px;cursor:pointer;font-weight:600}.cw-sidebar .cw-avatar{width:30px;height:30px}.cw-tabs a.active{background:#e8f0fe}.cw-head{padding-right:40px}.cw-head .cw-meta{margin-top:18px}.cw-review section>.cw-title{font-size:26px}.cw-review-toolbar{flex-direction:row-reverse;justify-content:flex-end}.cw-review-toolbar button:disabled{background:#e0e0e0;color:#888;border-color:#e0e0e0;cursor:default}.cw-overview{vertical-align:top}.cw-overview[hidden]{display:none!important}#comments{border-top:1px solid #dadce0;margin:0 28px;padding:28px 0}.cw-person:hover{background:#f1f3f4}.cw-preview{overflow-wrap:anywhere}.cw-sidebar{overflow-y:auto}.cw-shell{min-width:0}.cw-menu summary{padding:0 10px}.cw-student-grid #comments{margin:0}
    .modal { display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); justify-content: center; align-items: center; z-index: 2000; }
    .modal-content { background: white; padding: 24px; border-radius: 12px; width: 400px; }
    .modal-content input { width: 100%; padding: 10px; margin: 6px 0 14px 0; border: 1px solid #dadce0; border-radius: 6px; }
    .modal-actions { display: flex; justify-content: flex-end; gap: 10px; }
    .btn-primary { background: #1a73e8; color: white; border: none; padding: 8px 18px; border-radius: 6px; cursor: pointer; }
    .btn-cancel { background: transparent; color: #5f6368; border: none; padding: 8px 14px; cursor: pointer; }

body{background:#fff;color:#3c4043;overflow-x:hidden}.cw-shell{margin:64px 0 0 280px;padding:0 0 60px;max-width:none;min-height:calc(100vh - 64px);border-radius:0;transition:margin-left .2s ease}.cw-shell.expanded{margin-left:72px}.cw-top{display:flex;padding:12px 26px;margin:0}.cw-tabs{padding-left:26px}@media(max-width:900px){.cw-shell{margin-left:280px}.cw-shell.expanded{margin-left:72px}}
.cw-switch{width:48px;height:28px;border:0;border-radius:20px;background:#777;vertical-align:middle;cursor:pointer;padding:3px;text-align:left}.cw-switch.on{background:#0b57d0;text-align:right}.cw-switch:before{content:'';display:inline-block;width:22px;height:22px;background:white;border-radius:50%}.cw-person{gap:14px}.cw-roster select{max-width:240px;background:#f1f3f4}.cw-person .cw-grade{margin-left:auto;font-weight:400}.cw-overview{cursor:pointer}

.cw-student-grid{grid-template-columns:minmax(0,1fr) minmax(260px,320px);padding:24px 28px;gap:20px 26px;align-items:start}.cw-student-grid>.cw-card:first-child{grid-column:1;grid-row:1;padding:0}.cw-student-grid .cw-student-side{grid-column:2;grid-row:1 / span 2;min-width:0}.cw-student-grid #comments{grid-column:1;grid-row:2;border:0;padding:16px 0}.cw-student-side .cw-card{background:#e9eef6;border:0;border-radius:14px;box-shadow:none;padding:20px;margin:0 0 16px}.cw-work-heading{display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:18px}.cw-work-heading h2{font-size:23px;font-weight:400;margin:0}.cw-work-heading span{font-size:14px}.cw-student-side .cw-btn{width:100%;justify-content:center}.cw-student-side #cwTurnIn{margin-top:16px}.cw-add-menu{position:relative}.cw-add-menu summary{list-style:none;background:transparent;border-color:#747775}.cw-add-menu summary::-webkit-details-marker{display:none}.cw-add-options{position:absolute;top:100%;left:0;right:0;background:#f0f4f9;box-shadow:0 4px 12px #0003;border-radius:6px;z-index:30;padding:6px 0}.cw-add-options button{display:block;width:100%;text-align:left;border:0;background:none;padding:16px;font:inherit;cursor:pointer}.cw-add-options button:hover{background:#dce6f4}.cw-attachment-preview{display:flex;align-items:center;justify-content:space-between;gap:8px;background:white;padding:12px;border-radius:8px;margin-top:12px;overflow-wrap:anywhere}.cw-attachment-preview[hidden]{display:none}.cw-attachment-preview button{border:0;background:none;font-size:22px;cursor:pointer}.cw-private-card h3{font-weight:500;margin:0 0 12px}.cw-student-grid .cw-title{font-size:34px}.cw-student-grid .cw-head{padding-right:0}.cw-student-grid .cw-meta{margin-top:12px}.cw-student-grid .cw-desc{min-height:48px}.cw-student-grid #comments textarea{min-height:48px}.cw-student-grid #comments summary{color:#0b57d0;cursor:pointer;list-style:none}.cw-student-grid #comments summary::-webkit-details-marker{display:none}@media(max-width:1050px){.cw-student-grid{grid-template-columns:1fr}.cw-student-grid>.cw-card:first-child,.cw-student-grid .cw-student-side,.cw-student-grid #comments{grid-column:1;grid-row:auto}}

.cw-student-preview[hidden],#cwEmpty[hidden]{display:none!important}
.cw-person[data-late="true"] small{color:#b3261e}

        /* Assignment header metadata: scoped to avoid changing existing badges */
        .cw-head .cw-meta-clean {
            margin-top: 10px;
            line-height: 1.5;
            min-width: 0;
        }
        .cw-meta-byline {
            display: flex;
            align-items: baseline;
            flex-wrap: wrap;
            gap: 6px;
            font-size: 14px;
            color: #5f6368;
            margin-bottom: 12px;
        }
        .cw-meta-byline strong { color: #3c4043; font-weight: 500; }
        .cw-meta-pills { display: flex; flex-wrap: wrap; gap: 8px; }
        .cw-meta-pill {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 6px 12px;
            border-radius: 20px;
            font-size: 13px;
            line-height: 1.4;
            font-weight: 500;
            max-width: 100%;
            overflow-wrap: anywhere;
        }
        .cw-meta-pill svg { flex-shrink: 0; }
        .cw-meta-kind { background: #e8f0fe; color: #174ea6; }
        .cw-meta-due { background: #fef7e0; color: #875000; }
        .cw-meta-points { background: #e6f4ea; color: #137333; }


        /* Student question response only */
        .cw-response-card{max-width:850px;margin:12px 28px 24px;padding:24px;border:1px solid #dadce0;border-radius:14px;background:#fff}
        .cw-response-head{display:flex;align-items:center;justify-content:space-between;gap:12px;margin-bottom:18px}
        .cw-response-head h2{margin:0;font-size:22px;font-weight:500}
        .cw-response-status{font-size:14px;color:#5f6368}.cw-response-status.done{color:#137333;font-weight:500}
        .cw-response-option{display:flex;align-items:center;gap:12px;border:1px solid #dadce0;border-radius:10px;padding:15px;margin:10px 0;cursor:pointer;overflow-wrap:anywhere}
        .cw-response-option span{flex:1;min-width:0}.cw-response-option input{accent-color:#0b57d0;width:18px;height:18px;flex-shrink:0;margin:0}
        .cw-response-option:has(input:checked),.cw-response-option.selected{background:#e8f0fe;border-color:#0b57d0;color:#174ea6}
        .cw-response-option:has(input:disabled){cursor:default}.cw-response-option small{font-size:12px;font-weight:500}
        .cw-response-confirm{margin-top:20px;color:#137333;font-size:14px;line-height:1.5}
        .cw-response-text{padding:16px;border:1px solid #dadce0;border-radius:10px;overflow-wrap:anywhere;white-space:pre-wrap}
        .cw-response-actions{display:flex;justify-content:flex-end;margin-top:20px}
        .cw-response-actions button:disabled{opacity:.55;cursor:default}

/* Teacher question review only */
.qr-work{padding:26px 28px 40px;color:#202124}.qr-header{display:flex;justify-content:space-between;align-items:center;gap:16px}.qr-header h2{font-size:28px;font-weight:400;margin:5px 0 0;overflow-wrap:anywhere}.qr-kicker,.qr-hint,.qr-filter-label{font-size:13px;color:#5f6368}.qr-points{background:#eef2f7;padding:10px 16px;border-radius:20px;white-space:nowrap;font-size:14px}.qr-stats{display:flex;gap:0;margin:24px 0}.qr-stats>div{padding:0 26px;border-right:1px solid #dadce0}.qr-stats>div:first-child{padding-left:0}.qr-stats>div:last-child{border:0}.qr-stats strong{display:block;font-size:32px;font-weight:400}.qr-stats span{font-size:14px;color:#5f6368}.qr-layout{display:grid;grid-template-columns:minmax(220px,32%) minmax(0,1fr);border:1px solid #dadce0;border-radius:14px;overflow:hidden;min-height:340px}.qr-roster{border-right:1px solid #dadce0;background:#fafbfc;padding:20px 0}.qr-roster h3{font-size:17px;margin:0 18px 16px}.qr-filter-label{display:block;margin:0 18px 6px}.qr-roster select{margin:0 18px 16px;width:calc(100% - 36px)}.qr-person{display:flex;align-items:center;gap:12px;border:0;border-top:1px solid #e7e9ed;background:transparent;width:100%;padding:16px 18px;text-align:left;cursor:pointer;color:inherit;font:inherit}.qr-person.selected{background:#e8f0fe;box-shadow:inset 3px 0 #0b57d0}.qr-person:hover{background:#eef3fa}.qr-avatar{display:grid;place-items:center;flex-shrink:0;width:40px;height:40px;border-radius:50%;background:#d3e3fd;color:#174ea6;font-weight:600}.qr-name{flex:1;min-width:0;overflow-wrap:anywhere}.qr-name small,.qr-person-head small{display:block;font-size:12px;color:#5f6368;margin-top:4px}.qr-score{color:#137333;font-size:14px;white-space:nowrap}.qr-review{padding:24px;min-width:0}.qr-person-head{display:flex;align-items:center;gap:12px}.qr-person-head h3{margin:0;font-size:19px;font-weight:500}.qr-status{margin-left:auto;color:#5f6368;font-size:13px}.qr-status.graded{color:#137333}.qr-panel h4{margin:24px 0 8px;font-size:15px}.qr-option{display:flex;align-items:center;gap:12px;padding:13px;border:1px solid #dadce0;border-radius:9px;margin:8px 0;overflow-wrap:anywhere}.qr-option>span:nth-child(2){flex:1;min-width:0}.qr-option.chosen{background:#e8f0fe;border-color:#0b57d0;color:#174ea6}.qr-option small{font-size:11px}.qr-answer{padding:16px;border-radius:9px;background:#f1f3f4;white-space:pre-wrap;overflow-wrap:anywhere}.qr-form{margin-top:24px;border-top:1px solid #dadce0;padding-top:20px}.qr-form label{display:block;font-size:14px;font-weight:500;margin:0 0 9px}.qr-form label small{font-weight:400;color:#5f6368}.qr-grade-row{display:flex;align-items:center;gap:10px;margin-bottom:22px;flex-wrap:wrap}.qr-grade-row input{width:100px}.qr-grade-row span{font-size:12px;color:#5f6368}.qr-form textarea{resize:vertical}.qr-actions{display:flex;justify-content:flex-end;margin-top:16px}.qr-empty{padding:16px;color:#5f6368;font-size:14px}.qr-late{color:#b3261e;font-size:13px}.qr-work [hidden]{display:none!important}@media(max-width:950px){.qr-layout{grid-template-columns:1fr}.qr-roster{border-right:0;border-bottom:1px solid #dadce0}.qr-work{padding:18px}.qr-review{padding:18px}}


/* Detail-only presentation. Keep the existing sidebar and JS layout states. */
.cw-shell { min-width:0; max-width:none; }
.cw-shell .cw-card { min-width:0; }
.cw-shell .cw-title { font-size:clamp(22px,2.5vw,32px); font-weight:500; }
.cw-shell .cw-icon { background:#e8f0fe; color:#0b57d0; }
.cw-shell .cw-input,.cw-shell .cw-textarea { border:1px solid #c5ccd6; border-radius:8px; padding:10px 12px; }
.cw-shell .cw-input:focus,.cw-shell .cw-textarea:focus { outline:2px solid #0b57d0; outline-offset:-1px; }
.cw-shell .cw-tabs a.active { background:#edf3fc; }
.cw-shell .cw-student-grid { gap:24px; align-items:start; }
.cw-shell .cw-student-side .cw-card { background:#f1f5fb; border:1px solid #dce2eb; border-radius:14px; }
.cw-shell .cw-list-item,.cw-shell .cw-preview { border:1px solid #dce2eb; border-radius:12px; }
.cw-shell .cw-review { grid-template-columns:minmax(220px,30%) minmax(0,1fr); }
.cw-shell .cw-review section { min-width:0; }
.cw-shell .cw-person.active { background:#e8f0fe; }
.cw-shell .cw-response-card { border-radius:14px; }
@media(max-width:1050px) { .cw-shell .cw-review { grid-template-columns:minmax(0,1fr); } .cw-shell .cw-student-grid { grid-template-columns:minmax(0,1fr); } }

</style>

</head>

<body>
<c:set var="hasTeaching" value="${not empty teachingClasses}" scope="request"/>
<c:set var="hasEnrolled" value="${not empty enrolledClasses}" scope="request"/>
<jsp:include page="navbar.jsp"/>
<jsp:include page="sidebar.jsp"/>
<div id="mainContent" class="cw-shell">

    <div class="cw-top">

        <a href="${ctx}/classroom/dashboard?page=classroom&amp;id=${selectedClass.classroomId}&amp;tab=classwork">← Classwork</a>

        <c:if test="${not empty selectedClass}">

            <span class="cw-muted">· <c:out value="${selectedClass.className}"/></span>

        </c:if>

    </div>



    <c:if test="${param.updated == '1'}"><div class="cw-ok">Saved.</div></c:if>

    <c:if test="${param.error == 'classworkFailed'}"><div class="cw-error">Changes could not be saved.</div></c:if>

    <c:if test="${param.error == 'quizSubmitFailed'}"><div class="cw-error">The quiz could not be submitted. It may already be submitted or closed.</div></c:if>

    <c:if test="${param.error == 'responseFailed'}"><div class="cw-error">Your response could not be saved.</div></c:if>

    <c:if test="${param.error == 'gradeFailed'}"><div class="cw-error">The grade could not be saved.</div></c:if>

    <c:if test="${param.error == 'attachmentFailed'}"><div class="cw-error">The attachment could not be added.</div></c:if>

    <c:if test="${param.error == 'questionFailed'}"><div class="cw-error">The question could not be saved.</div></c:if>

    <c:if test="${param.error == 'rubricFailed'}"><div class="cw-error">The rubric could not be saved.</div></c:if>

    <c:if test="${param.error == 'commentFailed'}"><div class="cw-error">The comment could not be posted.</div></c:if>



    <c:if test="${isTeacher}"><nav class="cw-tabs"><a class="${activeView != 'work' ? 'active' : ''}" href="${ctx}/classroom/classwork?id=${classwork.assignmentId}&amp;view=instructions">Instructions</a><a class="${activeView == 'work' ? 'active' : ''}" href="${ctx}/classroom/classwork?id=${classwork.assignmentId}&amp;view=work">Student work</a></nav></c:if>

<div class="${not isTeacher and classwork.assignment ? 'cw-student-grid' : ''}">
    <div class="cw-card" style="${isTeacher and activeView == 'work' ? 'display:none' : ''}">

        <div class="cw-head">

            <div class="cw-icon">

                <c:choose>

                    <c:when test="${classwork.quiz}"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:when>

                    <c:when test="${classwork.question}"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:when>

                    <c:otherwise><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4V2h6v2M8 10h8M8 14h8"/></svg></c:otherwise>

                </c:choose>

            </div>

            <div style="flex:1;min-width:0;">

                <h1 class="cw-title"><c:out value="${classwork.title}"/>

                    <c:if test="${classwork.draft}"><span class="cw-badge draft">Draft</span></c:if>

                    <c:if test="${classwork.scheduled}"><span class="cw-badge scheduled">Scheduled</span></c:if>

                </h1>

                <div class="cw-meta cw-meta-clean">
                    <div class="cw-meta-byline">
                        <strong><c:out value="${classwork.teacherName}"/></strong>
                        <span aria-hidden="true">·</span>
                        <fmt:formatDate value="${classwork.createdAt}" pattern="MMM d, yyyy"/>
                    </div>
                    <div class="cw-meta-pills">
                        <span class="cw-meta-pill cw-meta-kind">
                            <c:choose>
                                <c:when test="${classwork.quiz}">Quiz</c:when>
                                <c:when test="${classwork.question}">Question</c:when>
                                <c:otherwise>Assignment</c:otherwise>
                            </c:choose>
                        </span>
                        <c:if test="${not empty classwork.dueDate}">
                            <span class="cw-meta-pill cw-meta-due">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4M17 3v4M3 10h18"/></svg>
                                <span>Due <fmt:formatDate value="${classwork.dueDate}" pattern="MMM d, yyyy h:mm a"/></span>
                            </span>
                        </c:if>
                        <c:if test="${classwork.maxPoints != null}">
                            <span class="cw-meta-pill cw-meta-points">
                                <c:out value="${classwork.maxPoints}"/> points
                            </span>
                        </c:if>
                    </div>
                </div>

            </div>

        </div>



        <c:if test="${isTeacher}"><details class="cw-menu" style="float:right"><summary>⋮</summary><div><button type="button" onclick="document.getElementById('cwEdit').style.display='block';document.getElementById('cwEdit').scrollIntoView();this.closest('details').open=false">Edit</button><form method="post" action="${ctx}/classroom/classwork/delete" onsubmit="return confirm('Delete classwork?')"><input type="hidden" name="assignmentId" value="${classwork.assignmentId}"><input type="hidden" name="classroomId" value="${classwork.classroomId}"><button>Delete</button></form><button type="button" onclick="navigator.clipboard.writeText(location.href)">Copy link</button></div></details></c:if>
<c:if test="${not empty classwork.description}">

            <div class="cw-desc"><c:out value="${classwork.description}" escapeXml="false"/></div>

        </c:if>



        <c:if test="${not empty classwork.attachments}">

            <div class="cw-section">

                <h3>Attachments</h3>

                <c:forEach var="att" items="${classwork.attachments}">

                    <div style="margin-top:6px;">

                        <c:choose>

                            <c:when test="${not empty att.linkUrl}">

                                <a href="<c:out value='${att.linkUrl}'/>" target="_blank" rel="noopener noreferrer">🔗 Link</a>

                            </c:when>

                            <c:otherwise>

                                <a href="${ctx}/classroom/classwork/attachment/download?attachmentId=${att.attachmentId}"><c:out value="${att.originalName}"/></a>

                            </c:otherwise>

                        </c:choose>

                        <c:if test="${isTeacher}">

                            <form method="post" action="${ctx}/classroom/classwork/attachment/delete" style="display:inline;margin-left:8px;" onsubmit="return confirm('Remove this attachment?');">

                                <input type="hidden" name="attachmentId" value="${att.attachmentId}">

                                <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                                <button type="submit" class="cw-btn danger" style="padding:2px 10px;font-size:12px;">Remove</button>

                            </form>

                        </c:if>

                    </div>

                </c:forEach>

            </div>

        </c:if>



        <c:if test="${isTeacher and not classwork.assignment}"><div class="cw-section"><h3>Teacher statistics</h3>

                <div class="cw-muted">

                    <c:out value="${classwork.assignedCount}"/> assigned ·

                    <c:out value="${classwork.turnedInCount}"/> turned in ·

                    <c:out value="${classwork.toReviewCount}"/> to review ·

                    <c:out value="${classwork.gradedCount}"/> graded

                </div>

            </div>

        </c:if>



        <c:if test="${not empty classwork.rubric}">

            <div class="cw-section">

                <h3>Rubric: <c:out value="${classwork.rubric.title}"/></h3>

                <c:forEach var="cr" items="${classwork.rubric.criteria}">

                    <div class="cw-list-item">

                        <strong><c:out value="${cr.title}"/></strong>

                        <c:if test="${cr.maxPoints != null}"><span class="cw-muted"> · <c:out value="${cr.maxPoints}"/> pts</span></c:if>

                        <c:if test="${not empty cr.description}"><div class="cw-muted"><c:out value="${cr.description}" escapeXml="false"/></div></c:if>

                    </div>

                </c:forEach>

            </div>

        </c:if>

    </div>



    <%-- STUDENT ACTIONS --%>

    <c:if test="${not isTeacher}">

        <c:choose>

            <c:when test="${classwork.quiz}">

                <c:choose>

                    <c:when test="${empty myAttempt or myAttempt.status == 'IN_PROGRESS'}">

                        <div class="cw-card">

                            <h2 style="margin-top:0;font-size:19px;">Your answers</h2>

                            <c:choose>

                                <c:when test="${empty classwork.quizQuestions}">

                                    <p class="cw-muted">This quiz has no questions yet.</p>

                                </c:when>

                                <c:otherwise>

                                    <form method="post" action="${ctx}/classroom/quiz/submit">

                                        <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                                        <c:forEach var="q" items="${classwork.quizQuestions}" varStatus="qs">

                                            <div class="cw-question">

                                                <div style="font-weight:500;">Q${qs.index + 1}. <c:out value="${q.questionText}" escapeXml="false"/> <span class="cw-muted">(<c:out value="${q.points}"/> pts)</span></div>

                                                <c:choose>

                                                    <c:when test="${q.questionType == 'SHORT_ANSWER'}">

                                                        <label class="cw-label">Your answer</label>

                                                        <input class="cw-input" type="text" name="answer_${q.questionId}" maxlength="2000">

                                                    </c:when>

                                                    <c:otherwise>

                                                        <c:forEach var="o" items="${q.options}">

                                                            <label class="cw-option">

                                                                <input type="radio" name="option_${q.questionId}" value="${o.optionId}" required>

                                                                <span><c:out value="${o.optionText}"/></span>

                                                            </label>

                                                        </c:forEach>

                                                    </c:otherwise>

                                                </c:choose>

                                            </div>

                                        </c:forEach>

                                        <div style="margin-top:16px;"><button type="submit" class="cw-btn primary">Submit quiz</button></div>

                                    </form>

                                </c:otherwise>

                            </c:choose>

                        </div>

                    </c:when>

                    <c:otherwise>

                        <div class="cw-card">

                            <h2 style="margin-top:0;font-size:19px;">Quiz submitted</h2>

                            <p class="cw-muted">

                                Status: <c:out value="${myAttempt.status}"/>

                                <c:if test="${myAttempt.returned or myAttempt.status == 'GRADED'}">

                                    · Score: <strong><c:out value="${myAttempt.score}"/></strong>

                                    <c:if test="${classwork.maxPoints != null}"> / <c:out value="${classwork.maxPoints}"/></c:if>

                                </c:if>

                            </p>

                            <c:forEach var="q" items="${classwork.quizQuestions}" varStatus="qs">

                                <div class="cw-question">

                                    <div style="font-weight:500;">Q${qs.index + 1}. <c:out value="${q.questionText}" escapeXml="false"/></div>

                                    <c:set var="myAns" value="${null}"/>

                                    <c:forEach var="ans" items="${myAttempt.answers}">

                                        <c:if test="${ans.questionId == q.questionId}"><c:set var="myAns" value="${ans}"/></c:if>

                                    </c:forEach>

                                    <div class="cw-muted" style="margin-top:6px;">

                                        Your answer:

                                        <c:choose>

                                            <c:when test="${not empty myAns.answerText}"><c:out value="${myAns.answerText}"/></c:when>

                                            <c:otherwise>

                                                <c:forEach var="o" items="${q.options}">

                                                    <c:if test="${o.optionId == myAns.selectedOptionId}"><c:out value="${o.optionText}"/></c:if>

                                                </c:forEach>

                                            </c:otherwise>

                                        </c:choose>

                                    </div>

                                </div>

                            </c:forEach>

                        </div>

                    </c:otherwise>

                </c:choose>

            </c:when>



            <c:when test="${classwork.question}">
                <div class="cw-card cw-response-card">
                    <div class="cw-response-head">
                        <h2>Your answer</h2>
                        <c:choose>
                            <c:when test="${not empty myResponse}"><span class="cw-response-status done">Turned in</span></c:when>
                            <c:otherwise><span class="cw-response-status">Assigned</span></c:otherwise>
                        </c:choose>
                    </div>
                    <c:choose>
                        <c:when test="${not empty myResponse}">
                            <c:choose>
                                <c:when test="${not empty myResponse.optionId}">
                                    <c:set var="selectedOptionFound" value="false"/>
                                    <c:forEach var="o" items="${classwork.questionOptions}">
                                        <label class="cw-response-option ${o.optionId eq myResponse.optionId ? 'selected' : ''}">
                                            <input type="radio" disabled ${o.optionId eq myResponse.optionId ? 'checked' : ''}>
                                            <span><c:out value="${o.optionText}"/></span>
                                            <c:if test="${o.optionId eq myResponse.optionId}">
                                                <c:set var="selectedOptionFound" value="true"/>
                                                <small>Your answer</small>
                                            </c:if>
                                        </label>
                                    </c:forEach>
                                    <c:if test="${not selectedOptionFound}"><p class="cw-muted">Your selected option is no longer available.</p></c:if>
                                </c:when>
                                <c:otherwise>
                                    <div class="cw-response-text"><c:out value="${myResponse.responseText}" escapeXml="false"/></div>
                                </c:otherwise>
                            </c:choose>
                            <div class="cw-response-confirm" role="status">&#10003; Answer submitted successfully. You cannot change your answer.</div>
                            <c:if test="${not empty myResponse.createdAt}"><p class="cw-muted">Submitted <fmt:formatDate value="${myResponse.createdAt}" pattern="MMM d, yyyy h:mm a"/></p></c:if>
                            <c:if test="${myResponse.grade != null}"><p><strong>Grade: <c:out value="${myResponse.grade}"/><c:if test="${classwork.maxPoints != null}"> / <c:out value="${classwork.maxPoints}"/></c:if></strong></p></c:if>
                            <c:if test="${not empty myResponse.feedback}"><div class="cw-muted">Feedback: <c:out value="${myResponse.feedback}" escapeXml="false"/></div></c:if>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${ctx}/classroom/question/respond" onsubmit="if (!confirm('Submit your answer? You cannot change it afterwards.')) return false; this.querySelector('button[type=submit]').disabled=true; return true;">
                                <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">
                                <c:choose>
                                    <c:when test="${not empty classwork.questionOptions}">
                                        <p class="cw-muted">Choose one answer.</p>
                                        <c:forEach var="o" items="${classwork.questionOptions}">
                                            <label class="cw-response-option">
                                                <input type="radio" name="optionId" value="${o.optionId}" required>
                                                <span><c:out value="${o.optionText}"/></span>
                                            </label>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <label class="cw-label" for="cwQuestionAnswer">Your answer</label>
                                        <textarea id="cwQuestionAnswer" class="cw-textarea" name="responseText" maxlength="20000" required></textarea>
                                    </c:otherwise>
                                </c:choose>
                                <div class="cw-response-actions"><button type="submit" class="cw-btn primary">Submit</button></div>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:when>

            <c:otherwise>

                <aside class="cw-student-side">
<div class="cw-card cw-work-card">
  <div class="cw-work-heading"><h2>Your work</h2><span><c:choose><c:when test="${mySubmission.returned}">Returned</c:when><c:when test="${mySubmission.turnedIn}"><c:out value="${mySubmission.statusLabel}"/></c:when><c:otherwise>Assigned</c:otherwise></c:choose></span></div>
  <c:if test="${not empty mySubmission and mySubmission.turnedIn}">
    <c:if test="${not empty mySubmission.originalName}"><p><a href="${ctx}/classroom/assignment/submission-download?submissionId=${mySubmission.submissionId}"><c:out value="${mySubmission.originalName}"/></a></p></c:if>
    <c:if test="${not empty mySubmission.linkUrl}"><p><a href="<c:out value='${mySubmission.linkUrl}'/>" target="_blank" rel="noopener noreferrer">Open link</a></p></c:if>
    <c:if test="${not empty mySubmission.textAnswer}"><p><c:out value="${mySubmission.textAnswer}"/></p></c:if>
    <c:if test="${mySubmission.returned and mySubmission.grade != null}"><p>Grade: ${mySubmission.grade}<c:if test="${classwork.maxPoints != null}"> / ${classwork.maxPoints}</c:if></p></c:if>
    <c:if test="${mySubmission.canUnsubmit}"><form method="post" action="${ctx}/classroom/assignment/unsubmit" onsubmit="return confirm('Unsubmit your work?')"><input type="hidden" name="assignmentId" value="${classwork.assignmentId}"><input type="hidden" name="classroomId" value="${classwork.classroomId}"><button class="cw-btn">Unsubmit</button></form></c:if>
  </c:if>
  <c:if test="${empty mySubmission or not mySubmission.turnedIn}">
    <c:choose><c:when test="${classwork.acceptingSubmissions}">
    <form id="cwStudentSubmit" method="post" action="${ctx}/classroom/assignment/submit" enctype="multipart/form-data" onsubmit="return confirm('Submit your work?')">
      <input type="hidden" name="assignmentId" value="${classwork.assignmentId}"><input type="hidden" name="classroomId" value="${classwork.classroomId}">
      <details id="cwAddMenu" class="cw-add-menu"><summary class="cw-btn">＋ Add or create</summary><div class="cw-add-options"><button type="button" onclick="cwAddLink()">↗ &nbsp; Link</button><button type="button" onclick="document.getElementById('cwAddMenu').open=false;document.getElementById('cwFile').click()">📎 &nbsp; File</button></div></details>
      <input type="file" name="file" id="cwFile" hidden>
      <div id="cwFilePreview" class="cw-attachment-preview" hidden><span id="cwFileName"></span><button type="button" onclick="document.getElementById('cwFile').value='';cwRefreshWork()">×</button></div>
      <div id="cwLinkPanel" hidden><label class="cw-label" for="cwLink">Link</label><input class="cw-input" id="cwLink" type="url" name="linkUrl" maxlength="500" placeholder="https://..."><button type="button" class="cw-btn" onclick="document.getElementById('cwLink').value='';document.getElementById('cwLinkPanel').hidden=true;cwRefreshWork()">Remove link</button></div>
      <input type="hidden" name="textAnswer" value="">
      <button type="submit" class="cw-btn primary" id="cwTurnIn">Mark as Done</button>
    </form></c:when><c:otherwise><p class="cw-muted">Submissions are closed.</p></c:otherwise></c:choose>
  </c:if>
</div>
<div class="cw-card cw-private-card"><h3>Private feedback</h3><c:choose><c:when test="${mySubmission.returned and not empty mySubmission.feedback}"><p><c:out value="${mySubmission.feedback}"/></p></c:when><c:otherwise><p class="cw-muted">No feedback yet.</p></c:otherwise></c:choose></div>
</aside>
</c:otherwise>

        </c:choose>

    </c:if>



    <%-- TEACHER: quiz questions, submissions, responses, rubric, edit --%>

    <c:if test="${isTeacher}">

        <c:if test="${classwork.quiz}">

            <div class="cw-card">

                <h2 style="margin-top:0;font-size:19px;">Quiz questions</h2>

                <c:forEach var="q" items="${classwork.quizQuestions}" varStatus="qs">

                    <div class="cw-question">

                        <div style="font-weight:500;">Q${qs.index + 1}. <c:out value="${q.questionText}" escapeXml="false"/> <span class="cw-muted">(<c:out value="${q.points}"/> pts, <c:out value="${q.questionType}"/>)</span></div>

                        <c:if test="${not empty q.correctAnswer}"><div class="cw-muted">Correct answer: <c:out value="${q.correctAnswer}"/></div></c:if>

                        <c:forEach var="o" items="${q.options}">

                            <div class="cw-muted" style="margin-left:8px;">

                                <c:if test="${o.correct}">✓ </c:if><c:out value="${o.optionText}"/>

                            </div>

                        </c:forEach>

                        <form method="post" action="${ctx}/classroom/quiz/question/delete" style="margin-top:8px;" onsubmit="return confirm('Delete this question?');">

                            <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                            <input type="hidden" name="questionId" value="${q.questionId}">

                            <button type="submit" class="cw-btn danger" style="padding:4px 12px;font-size:12px;">Delete question</button>

                        </form>

                    </div>

                </c:forEach>

                <div class="cw-section">

                    <h3>Add question</h3>

                    <form method="post" action="${ctx}/classroom/quiz/question/add">

                        <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                        <label class="cw-label">Question text</label>

                        <textarea class="cw-textarea" name="questionText" required></textarea>

                        <div class="cw-row">

                            <div>

                                <label class="cw-label">Type</label>

                                <select class="cw-input" name="questionType">

                                    <option value="MULTIPLE_CHOICE">Multiple choice</option>

                                    <option value="TRUE_FALSE">True / False</option>

                                    <option value="SHORT_ANSWER">Short answer</option>

                                </select>

                            </div>

                            <div>

                                <label class="cw-label">Points</label>

                                <input class="cw-input" type="number" name="points" min="0" value="1" style="width:100px;">

                            </div>

                            <div class="grow">

                                <label class="cw-label">Correct answer (short answer / true-false)</label>

                                <input class="cw-input" type="text" name="correctAnswer">

                            </div>

                        </div>

                        <label class="cw-label">Choices for multiple choice (one per line, prefix the correct one with *)</label>

                        <textarea class="cw-textarea" name="optionsText" rows="3"></textarea>

                        <div style="margin-top:10px;"><button type="submit" class="cw-btn primary">Add question</button></div>

                    </form>

                </div>

            </div>



            <div class="cw-card">

                <h2 style="margin-top:0;font-size:19px;">Attempts</h2>

                <c:choose>

                    <c:when test="${empty attempts}"><p class="cw-muted">No attempts yet.</p></c:when>

                    <c:otherwise>

                        <c:forEach var="at" items="${attempts}">

                            <div class="cw-list-item">

                                <div><strong><c:out value="${at.studentName}"/></strong> · Score: <c:out value="${at.score}"/> · <c:out value="${at.status}"/>

                                    <c:if test="${at.returned}"><span class="cw-badge good">Returned</span></c:if>

                                </div>

                                <c:forEach var="ans" items="${at.answers}">

                                    <div class="cw-answer">

                                        <c:set var="q" value="${null}"/>

                                        <c:forEach var="item" items="${classwork.quizQuestions}">

                                            <c:if test="${item.questionId == ans.questionId}"><c:set var="q" value="${item}"/></c:if>

                                        </c:forEach>

                                        <div class="cw-muted"><c:out value="${q.questionText}" escapeXml="false"/></div>

                                        <div>Answer:

                                            <c:choose>

                                                <c:when test="${not empty ans.answerText}"><c:out value="${ans.answerText}"/></c:when>

                                                <c:otherwise>

                                                    <c:forEach var="o" items="${q.options}">

                                                        <c:if test="${o.optionId == ans.selectedOptionId}"><c:out value="${o.optionText}"/></c:if>

                                                    </c:forEach>

                                                </c:otherwise>

                                            </c:choose>

                                            <span class="cw-muted"> · Awarded: <c:out value="${ans.awardedPoints}"/></span>

                                        </div>

                                        <form method="post" action="${ctx}/classroom/quiz/grade-answer" class="cw-row">

                                            <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                                            <input type="hidden" name="answerId" value="${ans.answerId}">

                                            <div><label class="cw-label">Points</label><input class="cw-input" type="number" name="points" min="0" value="<c:out value='${ans.awardedPoints}'/>" style="width:100px;"></div>

                                            <div class="grow"><label class="cw-label">Feedback</label><input class="cw-input" type="text" name="feedback" value="<c:out value='${ans.feedback}'/>"></div>

                                            <button type="submit" class="cw-btn">Save answer</button>

                                        </form>

                                    </div>

                                </c:forEach>

                                <form method="post" action="${ctx}/classroom/quiz/return" class="cw-row">

                                    <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                                    <input type="hidden" name="attemptId" value="${at.attemptId}">

                                    <div><label class="cw-label">Final score</label><input class="cw-input" type="number" name="score" min="0" value="<c:out value='${at.score}'/>" style="width:120px;"></div>

                                    <div class="grow"><label class="cw-label">Overall feedback</label><input class="cw-input" type="text" name="feedback"></div>

                                    <button type="submit" class="cw-btn primary">Return quiz</button>

                                </form>

                            </div>

                        </c:forEach>

                    </c:otherwise>

                </c:choose>

            </div>

        </c:if>



        <c:if test="${classwork.question and activeView == 'work'}">
            <c:set var="qrGraded" value="${0}"/>
            <c:forEach var="r" items="${responses}">
                <c:if test="${r.grade != null}"><c:set var="qrGraded" value="${qrGraded + 1}"/></c:if>
            </c:forEach>
            <section class="qr-work" id="qrWork">
                <header class="qr-header">
                    <div><div class="qr-kicker">Question responses</div><h2><c:out value="${classwork.title}"/></h2></div>
                    <span class="qr-points"><c:choose><c:when test="${classwork.maxPoints != null}"><c:out value="${classwork.maxPoints}"/> points</c:when><c:otherwise>Ungraded</c:otherwise></c:choose></span>
                </header>
                <div class="qr-stats">
                    <div><strong>${fn:length(responses)}</strong><span>Responses</span></div>
                    <div><strong>${fn:length(responses) - qrGraded}</strong><span>To review</span></div>
                    <div><strong>${qrGraded}</strong><span>Graded</span></div>
                </div>
                <div class="qr-layout">
                    <aside class="qr-roster">
                        <h3>Submitted students</h3>
                        <label class="qr-filter-label" for="qrFilter">Filter responses</label>
                        <select id="qrFilter" class="cw-input"><option value="all">All responses</option><option value="pending">To review</option><option value="graded">Graded</option></select>
                        <div class="qr-list">
                            <c:forEach var="r" items="${responses}" varStatus="rs">
                                <button type="button" class="qr-person ${rs.first ? 'selected' : ''}" data-response="${r.responseId}" data-state="${r.grade != null ? 'graded' : 'pending'}" aria-pressed="${rs.first}">
                                    <span class="qr-avatar"><c:out value="${fn:substring(r.studentName,0,1)}"/></span>
                                    <span class="qr-name"><strong><c:out value="${r.studentName}"/></strong><small>${r.grade != null ? 'Graded' : 'Turned in'}</small></span>
                                    <c:if test="${r.grade != null}"><span class="qr-score"><c:out value="${r.grade}"/><c:if test="${classwork.maxPoints != null}">/${classwork.maxPoints}</c:if></span></c:if>
                                </button>
                            </c:forEach>
                        </div>
                        <p id="qrEmpty" class="qr-empty" ${not empty responses ? 'hidden' : ''}>No responses to display.</p>
                    </aside>
                    <div class="qr-review">
                        <div id="qrNoSelection" class="qr-empty" ${not empty responses ? 'hidden' : ''}>Student responses will appear here.</div>
                        <c:forEach var="r" items="${responses}" varStatus="rs">
                            <article class="qr-panel" data-panel="${r.responseId}" ${rs.first ? '' : 'hidden'}>
                                <div class="qr-person-head"><span class="qr-avatar"><c:out value="${fn:substring(r.studentName,0,1)}"/></span><div><h3><c:out value="${r.studentName}"/></h3><c:if test="${not empty r.createdAt}"><small>Submitted <fmt:formatDate value="${r.createdAt}" pattern="MMM d, yyyy h:mm a"/></small></c:if></div><span class="qr-status ${r.grade != null ? 'graded' : ''}">${r.grade != null ? 'Graded' : 'Submitted'}</span></div>
                                <c:if test="${not empty r.createdAt and not empty classwork.dueDate and r.createdAt gt classwork.dueDate}"><p class="qr-late">Submitted after due date</p></c:if>
                                <h4>Student's answer</h4>
                                <c:choose>
                                    <c:when test="${not empty r.optionId}">
                                        <p class="qr-hint">Multiple choice response</p>
                                        <c:set var="qrFound" value="false"/>
                                        <c:forEach var="o" items="${classwork.questionOptions}">
                                            <div class="qr-option ${o.optionId eq r.optionId ? 'chosen' : ''}"><span aria-hidden="true">${o.optionId eq r.optionId ? '◉' : '○'}</span><span><c:out value="${o.optionText}"/></span><c:if test="${o.optionId eq r.optionId}"><c:set var="qrFound" value="true"/><small>Selected answer</small></c:if></div>
                                        </c:forEach>
                                        <c:if test="${not qrFound}"><p class="qr-hint">The selected option is no longer available.</p></c:if>
                                    </c:when>
                                    <c:otherwise><p class="qr-hint">Short answer response</p><div class="qr-answer"><c:out value="${r.responseText}" escapeXml="false"/></div></c:otherwise>
                                </c:choose>
                                <form class="qr-form" method="post" action="${ctx}/classroom/question/grade">
                                    <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">
                                    <input type="hidden" name="responseId" value="${r.responseId}">
                                    <c:if test="${classwork.maxPoints != null}">
                                        <label for="qrGrade${r.responseId}">Grade</label>
                                        <div class="qr-grade-row"><input id="qrGrade${r.responseId}" class="cw-input" type="number" name="grade" min="0" max="${classwork.maxPoints}" step="1" required value="<c:out value='${r.grade}'/>"><strong>/ ${classwork.maxPoints}</strong><span>Maximum points</span></div>
                                    </c:if>
                                    <label for="qrFeedback${r.responseId}">Teacher feedback <small>(optional)</small></label>
                                    <textarea id="qrFeedback${r.responseId}" class="cw-textarea" name="feedback" maxlength="5000" rows="3" placeholder="Write feedback for this student..."><c:out value="${r.feedback}"/></textarea>
                                    <div class="qr-actions"><button type="submit" class="cw-btn primary">${r.grade != null ? 'Update grade' : (classwork.maxPoints != null ? 'Save grade' : 'Save feedback')}</button></div>
                                </form>
                            </article>
                        </c:forEach>
                    </div>
                </div>
            </section>
            <script>
            (function(){
                var root=document.getElementById('qrWork');
                if(!root)return;
                var rows=Array.from(root.querySelectorAll('[data-response]'));
                var panels=Array.from(root.querySelectorAll('[data-panel]'));
                var filter=root.querySelector('#qrFilter');
                function select(row){
                    rows.forEach(function(b){var on=b===row;b.classList.toggle('selected',on);b.setAttribute('aria-pressed',String(on));});
                    panels.forEach(function(p){p.hidden=!row||p.dataset.panel!==row.dataset.response;});
                    root.querySelector('#qrNoSelection').hidden=!!row;
                }
                rows.forEach(function(b){b.addEventListener('click',function(){select(b);});});
                filter.addEventListener('change',function(){
                    rows.forEach(function(b){b.hidden=filter.value!=='all'&&b.dataset.state!==filter.value;});
                    var visible=rows.filter(function(b){return !b.hidden;});
                    root.querySelector('#qrEmpty').hidden=visible.length>0;
                    select(visible.find(function(b){return b.classList.contains('selected');})||visible[0]);
                });
                var saved= sessionStorage.getItem('qrSelected:'+ '<c:out value="${classwork.assignmentId}"/>');
                select(rows.find(function(b){return b.dataset.response===saved;})||rows[0]);
                root.querySelectorAll('.qr-form').forEach(function(f){f.addEventListener('submit',function(){sessionStorage.setItem('qrSelected:'+ '<c:out value="${classwork.assignmentId}"/>',f.querySelector('[name=responseId]').value);});});
            })();
            </script>
        </c:if>

<c:if test="${classwork.assignment and activeView == 'work'}">
<div class="cw-review-toolbar"><span><c:choose><c:when test="${classwork.maxPoints != null}">${classwork.maxPoints} points</c:when><c:otherwise>Ungraded</c:otherwise></c:choose></span><button type="button" class="cw-btn primary" id="cwReturnSelected" disabled onclick="const f=document.querySelector('.cw-student-preview:not([hidden]) form');if(f)f.requestSubmit(f.querySelector('[value=return]'))">Return</button></div>
<div class="cw-review"><aside class="cw-roster"><h3>Submitted students</h3><select id="cwFilter" class="cw-input" onchange="cwFilterRoster(this.value)"><option value="all">All students</option><option value="returned">Returned</option><option value="submitted">Turned in</option><option value="late">Late submissions</option></select>
<c:forEach var="student" items="${assignedStudents}"><c:set var="sub" value="${submissionByStudent[student.userId]}"/><button type="button" class="cw-person" id="cwPerson${student.userId}" data-late="${sub.late}" data-status="${sub.returned ? 'returned' : (not empty sub and sub.turnedIn ? 'submitted' : 'assigned')}" onclick="cwSelect(this,'cwStudent${student.userId}')"><span class="cw-avatar"><c:out value="${fn:substring(student.fullName,0,1)}"/></span><span><strong><c:out value="${student.fullName}"/></strong><br><small><c:choose><c:when test="${empty sub or not sub.turnedIn}">Assigned</c:when><c:otherwise><c:out value="${sub.statusLabel}"/></c:otherwise></c:choose></small></span><c:if test="${classwork.maxPoints != null}"><span class="cw-grade">${empty sub.grade ? '—' : sub.grade}/${classwork.maxPoints}<c:if test="${not empty sub.grade and not sub.returned}"><small style="display:block;color:#5f6368">Draft</small></c:if></span></c:if></button></c:forEach>
<c:if test="${empty assignedStudents}"><p>No submissions yet.</p></c:if></aside>
<section><h1 class="cw-title"><c:out value="${classwork.title}"/></h1><div class="cw-counts"><span><strong>${toReviewCount}</strong>To review</span><span><strong>${assignedCount}</strong>Submitted</span><span><strong>${gradedCount}</strong>Graded</span></div><form method="post" action="${ctx}/classroom/classwork/accepting-submissions" style="margin:16px 0"><input type="hidden" name="assignmentId" value="${classwork.assignmentId}"><input type="hidden" name="enabled" value="${not classwork.acceptingSubmissions}"><button class="cw-switch ${classwork.acceptingSubmissions ? 'on' : ''}" type="submit" role="switch" aria-checked="${classwork.acceptingSubmissions}" aria-label="Accepting submissions"></button> Accepting submissions</form><select class="cw-input" style="max-width:240px;margin-bottom:20px" onchange="cwFilterRoster(this.value);document.getElementById('cwFilter').value=this.value"><option value="all">All</option><option value="submitted">Turned in</option><option value="late">Late submissions</option><option value="returned">Returned</option></select><div id="cwEmpty"><c:forEach var="student" items="${assignedStudents}"><c:set var="sub" value="${submissionByStudent[student.userId]}"/><div class="cw-preview cw-overview" data-late="${sub.late}" data-status="${sub.returned ? 'returned' : (not empty sub and sub.turnedIn ? 'submitted' : 'assigned')}" style="display:inline-block;margin:0 12px 12px 0;min-width:150px" onclick="document.getElementById('cwPerson${student.userId}').click()"><strong><c:out value="${student.fullName}"/></strong><p><c:choose><c:when test="${empty sub or not sub.turnedIn}">Assigned</c:when><c:otherwise><c:out value="${sub.statusLabel}"/></c:otherwise></c:choose></p></div></c:forEach><c:if test="${empty assignedStudents}">No submissions yet.</c:if></div>
<c:forEach var="student" items="${assignedStudents}"><c:set var="sub" value="${submissionByStudent[student.userId]}"/><div class="cw-preview cw-student-preview" id="cwStudent${student.userId}" hidden><h3><c:out value="${student.fullName}"/></h3><c:choose><c:when test="${empty sub or not sub.turnedIn}"><p class="cw-muted">Not turned in yet.</p></c:when><c:otherwise><p><c:out value="${sub.statusLabel}"/></p>
<c:if test="${not empty sub.submittedAt}"><p class="cw-muted">Submitted: <fmt:formatDate value="${sub.submittedAt}" pattern="MMM d, yyyy h:mm a"/></p></c:if>
<c:if test="${not empty classwork.dueDate}"><p class="cw-muted">Due: <fmt:formatDate value="${classwork.dueDate}" pattern="MMM d, yyyy h:mm a"/></p></c:if>
<c:if test="${sub.late}"><p style="color:#b3261e;font-weight:500">Submitted after due date</p></c:if>
<c:if test="${not empty sub.originalName}"><p><a href="${ctx}/classroom/assignment/submission-download?submissionId=${sub.submissionId}"><c:out value="${sub.originalName}"/></a></p></c:if><c:if test="${not empty sub.linkUrl}"><p><a href="<c:out value='${sub.linkUrl}'/>" target="_blank" rel="noopener noreferrer">Open link</a></p></c:if><div style="white-space:pre-wrap"><c:out value="${sub.textAnswer}"/></div><form method="post" action="${ctx}/classroom/classwork/review"><input type="hidden" name="assignmentId" value="${classwork.assignmentId}"><input type="hidden" name="submissionId" value="${sub.submissionId}"><c:if test="${classwork.maxPoints != null}"><label class="cw-label">Grade / ${classwork.maxPoints}</label><input class="cw-input" type="number" name="grade" min="0" max="${classwork.maxPoints}" step="1" required value="${sub.grade}"></c:if><label class="cw-label">Feedback</label><textarea class="cw-textarea" name="feedback"><c:out value="${sub.feedback}"/></textarea><div class="cw-row"><c:if test="${not sub.returned and classwork.maxPoints != null}"><button class="cw-btn" name="operation" value="grade">Save draft grade</button></c:if><button class="cw-btn primary" name="operation" value="return">Return</button></div></form></c:otherwise></c:choose></div></c:forEach></section></div></c:if>
        <div id="cwEdit" class="cw-card" style="display:none">

            <h2 style="margin-top:0;font-size:19px;">Edit classwork</h2>

            <c:set var="dueValue" value=""/>

            <c:if test="${not empty classwork.dueDate}"><fmt:formatDate var="dueValue" value="${classwork.dueDate}" pattern="yyyy-MM-dd'T'HH:mm"/></c:if>

            <c:set var="scheduledValue" value=""/>

            <c:if test="${not empty classwork.scheduledAt}"><fmt:formatDate var="scheduledValue" value="${classwork.scheduledAt}" pattern="yyyy-MM-dd'T'HH:mm"/></c:if>

            <form method="post" action="${ctx}/classroom/classwork/update"><input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                <input type="hidden" name="classroomId" value="${classwork.classroomId}">

                <input type="hidden" name="classworkType" value="${classwork.classworkType}">

                <label class="cw-label">Title</label>

                <input class="cw-input" type="text" name="title" maxlength="200" required value="<c:out value='${classwork.title}'/>">

                <label class="cw-label">Instructions</label>

                <textarea class="cw-textarea" name="description" maxlength="5000"><c:out value="${classwork.description}"/></textarea>

                <c:if test="${classwork.question}">

                    <label class="cw-label">Question text</label>

                    <textarea class="cw-textarea" name="questionText" maxlength="5000"><c:out value="${classwork.description}"/></textarea>

                </c:if>

                <div class="cw-row">

                    <div>

                        <label class="cw-label">Topic</label>

                        <select class="cw-input" name="topicId">

                            <option value="">No topic</option>

                            <c:forEach var="t" items="${topics}">

                                <option value="${t.topicId}" <c:if test="${classwork.topicId == t.topicId}">selected</c:if>><c:out value="${t.topicName}"/></option>

                            </c:forEach>

                        </select>

                    </div>

                    <div>

                        <label class="cw-label">Due date</label>

                        <input class="cw-input" type="datetime-local" name="dueDate" value="<c:out value='${dueValue}'/>">

                    </div>

                    <div>

                        <label class="cw-label">Points</label>

                        <input class="cw-input" type="number" name="maxPoints" min="0" value="<c:out value='${classwork.maxPoints}'/>">

                    </div>

                    <div>

                        <label class="cw-label">Status</label>

                        <select class="cw-input" name="status">

                            <option value="PUBLISHED" <c:if test="${classwork.published}">selected</c:if>>Published</option>

                            <option value="DRAFT" <c:if test="${classwork.draft}">selected</c:if>>Draft</option>

                            <option value="SCHEDULED" <c:if test="${classwork.scheduled}">selected</c:if>>Scheduled</option>

                        </select>

                    </div>

                </div>

                <label class="cw-label">Scheduled at</label>

                <input class="cw-input" type="datetime-local" name="scheduledAt" value="<c:out value='${scheduledValue}'/>">

                <label class="cw-label">Assign to (leave empty for everyone)</label>

                <select class="cw-input" name="recipientIds" multiple size="4">

                    <c:forEach var="st" items="${students}">

                        <option value="${st.userId}" <c:if test="${classwork.recipientIds.contains(st.userId)}">selected</c:if>><c:out value="${st.fullName}"/></option>

                    </c:forEach>

                </select>

                <label class="cw-label"><input type="checkbox" name="allowLate" <c:if test="${classwork.allowLate}">checked</c:if>> Allow late submissions</label>

                <label class="cw-label"><input type="checkbox" name="allowEditAnswers" <c:if test="${classwork.allowEditAnswers}">checked</c:if>> Allow students to edit answers</label>

                <label class="cw-label"><input type="checkbox" name="allowPeerReply" <c:if test="${classwork.allowPeerReply}">checked</c:if>> Allow peer replies</label>

                <label class="cw-label"><input type="checkbox" name="showClassSummary" <c:if test="${classwork.showClassSummary}">checked</c:if>> Show class summary</label>

                <div style="margin-top:12px;">

                    <button type="submit" class="cw-btn primary">Save changes</button>

                    <c:if test="${not classwork.published}">

                        <button type="submit" class="cw-btn" formaction="${ctx}/classroom/classwork/publish" formmethod="post" name="assignmentId" value="${classwork.assignmentId}">Publish now</button>

                    </c:if>

                </div>

            </form>



            <div class="cw-section">

                <h3>Add attachment</h3>

                <form method="post" action="${ctx}/classroom/classwork/attachment/add" enctype="multipart/form-data" class="cw-row">

                    <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                    <div><label class="cw-label">File</label><input class="cw-input" type="file" name="file"></div>

                    <div class="grow"><label class="cw-label">or link</label><input class="cw-input" type="url" name="linkUrl" placeholder="https://..."></div>

                    <button type="submit" class="cw-btn">Add</button>

                </form>

            </div>



            <div class="cw-section">

                <h3>Rubric</h3>

                <form method="post" action="${ctx}/classroom/classwork/rubric">

                    <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                    <label class="cw-label">Rubric title</label>

                    <input class="cw-input" type="text" name="rubricTitle" maxlength="200" value="<c:out value='${classwork.rubric.title}'/>">

                    <label class="cw-label">Criteria (one per line: Title | Description | Points)</label>

                    <textarea class="cw-textarea" name="rubricCriteriaText" rows="3"></textarea>

                    <div style="margin-top:10px;"><button type="submit" class="cw-btn">Save rubric</button></div>

                </form>

            </div>

        </div>

    </c:if>



    <%-- COMMENTS --%>

    <div class="cw-card" id="comments" style="${isTeacher and activeView == 'work' ? 'display:none' : ''}">

        <h2 style="margin-top:0;font-size:19px;">Class comments</h2>

        <c:choose>

            <c:when test="${empty comments}"><p class="cw-muted">No comments yet.</p></c:when>

            <c:otherwise>

                <c:forEach var="cm" items="${comments}"><c:if test="${not cm.privateComment}">

                    <div class="cw-comment">

                        <div class="cw-comment-head">

                            <span class="cw-comment-author"><c:out value="${cm.authorName}"/></span>

                            <span class="cw-comment-time"><fmt:formatDate value="${cm.createdAt}" pattern="MMM d, h:mm a"/></span>

                            <c:if test="${cm.privateComment}"><span class="cw-badge">Private</span></c:if>

                            <c:if test="${isTeacher or cm.authorId == user.userId}">

                                <form method="post" action="${ctx}/classroom/classwork/comment/delete" style="margin:0;" onsubmit="return confirm('Delete this comment?');">

                                    <input type="hidden" name="commentId" value="${cm.commentId}">

                                    <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

                                    <button type="submit" class="cw-btn danger" style="padding:0 6px;font-size:12px;border:0;">Delete</button>

                                </form>

                            </c:if>

                        </div>

                        <div class="cw-comment-body"><c:out value="${cm.content}"/></div>

                    </div>

                </c:if></c:forEach>

            </c:otherwise>

        </c:choose>

        <details <c:if test="${isTeacher}">open</c:if>><summary>▤ &nbsp; Add comment</summary><form method="post" action="${ctx}/classroom/classwork/comment" style="margin-top:12px;">

            <input type="hidden" name="assignmentId" value="${classwork.assignmentId}">

            <textarea class="cw-textarea" name="content" maxlength="2000" required placeholder="Add a class comment"></textarea>

            

            <div style="margin-top:8px;"><button type="submit" class="cw-btn primary">Post comment</button></div>

        </form></details>

    </div>

</div>
</div>

<script>function cwSelect(btn,id){document.querySelectorAll('.cw-student-preview').forEach(x=>x.hidden=true);document.querySelectorAll('.cw-person').forEach(x=>x.classList.remove('active'));document.getElementById('cwEmpty').hidden=true;document.getElementById(id).hidden=false;btn.classList.add('active');document.getElementById('cwReturnSelected').disabled=!document.getElementById(id).querySelector('form')}function cwFilterRoster(v){document.getElementById('cwReturnSelected').disabled=true;document.querySelectorAll('.cw-person,.cw-overview').forEach(x=>x.style.display=v==='all'||x.dataset.status===v||(v==='late'&&x.dataset.late==='true')?'':'none');document.querySelectorAll('.cw-student-preview').forEach(x=>x.hidden=true);document.getElementById('cwEmpty').hidden=false}function cwAddLink(){document.getElementById('cwAddMenu').open=false;document.getElementById('cwLinkPanel').hidden=false;document.getElementById('cwLink').focus()}
function cwRefreshWork(){const file=document.getElementById('cwFile');const link=document.getElementById('cwLink');if(!file||!link)return;const hasFile=file.files.length>0;document.getElementById('cwFilePreview').hidden=!hasFile;document.getElementById('cwFileName').textContent=hasFile?file.files[0].name:'';document.getElementById('cwTurnIn').textContent=hasFile||link.value.trim()?'Turn in':'Mark as Done'}
const studentForm=document.getElementById('cwStudentSubmit');if(studentForm){studentForm.addEventListener('input',cwRefreshWork);studentForm.addEventListener('change',cwRefreshWork);studentForm.addEventListener('submit',function(e){const f=document.getElementById('cwFile');if(f.files.length&&f.files[0].size>25*1024*1024){e.preventDefault();alert('File must be 25 MB or smaller.')}})}
</script>    <div id="createModal" class="modal">
        <div class="modal-content">
            <h3>Create class</h3>
            <form action="${pageContext.request.contextPath}/classroom/create" method="post">
                <input type="text" name="className" placeholder="Class name (required)" required>
                <input type="text" name="section" placeholder="Section">
                <input type="text" name="subject" placeholder="Subject">
                <input type="text" name="room" placeholder="Room">
                <div class="modal-actions">
                    <button type="button" class="btn-cancel" onclick="closeModal('createModal')">Cancel</button>
                    <button type="submit" class="btn-primary">Create</button>
                </div>
            </form>
        </div>
    </div>
    <!-- Join Class Modal -->
    <div id="joinModal" class="modal">
        <div class="modal-content">
            <h3>Join class</h3>
            <form action="${pageContext.request.contextPath}/classroom/join" method="post">
                <input type="text" name="classCode" placeholder="Class code" required>
                <div class="modal-actions">
                    <button type="button" class="btn-cancel" onclick="closeModal('joinModal')">Cancel</button>
                    <button type="submit" class="btn-primary">Join</button>
                </div>
            </form>
        </div>
    </div>
<script>
function toggleSidebar(){const sidebar=document.getElementById('sidebar');const main=document.getElementById('mainContent');sidebar.classList.toggle('collapsed');main.classList.toggle('expanded');localStorage.setItem('sidebarState',sidebar.classList.contains('collapsed')?'collapsed':'expanded');}
function openModal(id){document.getElementById(id).style.display='flex';}
function closeModal(id){document.getElementById(id).style.display='none';}
document.addEventListener('DOMContentLoaded',function(){if(localStorage.getItem('sidebarState')==='collapsed'){document.getElementById('sidebar').classList.add('collapsed');document.getElementById('mainContent').classList.add('expanded');}});
</script>
<c:if test="${isTeacher and classwork.assignment and activeView == 'work'}">
<script>
document.addEventListener('DOMContentLoaded', function () {
    var id = new URLSearchParams(window.location.search).get('studentId');
    if (id && /^\d+$/.test(id)) {
        var row = document.getElementById('cwPerson' + id);
        if (row) row.click();
    }
});
</script>
</c:if>
</body>

</html>












