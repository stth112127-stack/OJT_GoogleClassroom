<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="navAccount" value="${sessionScope.loggedInUser}" />
<nav class="navbar">
    <div class="nav-left">
        <button type="button" class="icon-btn" onclick="toggleSidebar()" title="Main menu">☰</button>
        <div class="logo">
            <span style="font-size:24px;">📗</span>
            <a href="${pageContext.request.contextPath}/classroom/dashboard" style="text-decoration:none;color:inherit;">Classroom</a>
        </div>
        <c:if test="${not empty selectedClass}">
            <span style="font-size:22px;color:#5f6368;">›</span>
            <div style="display:flex;flex-direction:column;">
                <span style="font-size:16px;font-weight:500;"><c:out value="${selectedClass.className}"/></span>
                <span style="font-size:12px;color:#5f6368;"><c:out value="${selectedClass.section}"/></span>
            </div>
        </c:if>
    </div>
    <div class="nav-right">
        <div id="gcNotiWrap" class="gc-noti-wrap" data-context="<c:out value='${pageContext.request.contextPath}'/>">
            <button type="button" id="gcNotiBell" class="icon-btn notif-btn" title="Notifications" aria-label="Notifications" aria-expanded="false" aria-controls="gcNotiPanel">
                🔔<span id="gcNotiBadge" class="notif-badge" hidden></span>
            </button>
            <section id="gcNotiPanel" class="gc-noti-panel" hidden aria-label="Notifications">
                <div class="gc-noti-head"><strong>Notifications</strong><button type="button" id="gcNotiClose" aria-label="Close notifications">✕</button></div>
                <div class="gc-noti-tools"><button type="button" id="gcNotiAll">Mark all as read</button></div>
                <div id="gcNotiList" class="gc-noti-list" aria-live="polite"></div>
            </section>
        </div>
        <div class="dropdown">
            <button type="button" class="icon-btn plus-btn" onclick="togglePlusMenu()" title="Create or join a class">+</button>
            <div id="plusDropdown" class="dropdown-menu">
                <a href="javascript:void(0)" onclick="openModal('joinModal'); togglePlusMenu();">Join class</a>
                <a href="javascript:void(0)" onclick="openModal('createModal'); togglePlusMenu();">Create class</a>
            </div>
        </div>
        <div class="user-badge" title="<c:out value='${navAccount.fullName}'/> (<c:out value='${navAccount.email}'/>)">
            <c:choose>
                <c:when test="${not empty navAccount.profilePicture}">
                    <c:url var="navPictureUrl" value="/classroom/settings/picture">
                        <c:param name="v" value="${navAccount.profilePicture}"/>
                    </c:url>
                    <img class="nav-profile-picture" src="${fn:escapeXml(navPictureUrl)}" alt="Profile picture" onerror="this.style.display='none';this.nextElementSibling.style.display='inline';">
                    <span style="display:none;"><c:out value="${fn:substring(navAccount.fullName,0,1)}"/></span>
                </c:when>
                <c:otherwise><c:out value="${fn:substring(navAccount.fullName,0,1)}"/></c:otherwise>
            </c:choose>
        </div>
        <a href="${pageContext.request.contextPath}/logout" class="logout-link">Logout</a>
    </div>
</nav>
<style>
    .navbar { height:64px; background:#fff; border-bottom:1px solid #e0e0e0; display:flex; align-items:center; justify-content:space-between; padding:0 20px; position:fixed; top:0; width:100%; z-index:1000; box-sizing:border-box; }
    .nav-left, .nav-right { display:flex; align-items:center; gap:15px; }
    .logo { display:flex; align-items:center; gap:8px; font-size:21px; color:#5f6368; font-weight:500; }
    .icon-btn { background:none; border:none; font-size:20px; cursor:pointer; width:40px; height:40px; border-radius:50%; color:#5f6368; display:flex; align-items:center; justify-content:center; }
    .icon-btn:hover { background-color:#f1f3f4; }
    .plus-btn { font-size:26px; }
    .notif-btn { position:relative; text-decoration:none; font-size:19px; }
    .notif-badge { position:absolute; top:1px; right:0; background:#d93025; color:#fff; font-size:10px; line-height:16px; min-width:16px; height:16px; padding:0 4px; border-radius:8px; text-align:center; font-weight:600; }
    .user-badge { width:34px; height:34px; border-radius:50%; background:#1a73e8; color:white; display:flex; align-items:center; justify-content:center; font-weight:bold; font-size:15px; overflow:hidden; flex-shrink:0; }
    .nav-profile-picture { width:100%; height:100%; border-radius:50%; object-fit:cover; display:block; }
    .logout-link { color:#d93025; text-decoration:none; font-size:14px; font-weight:500; }
    .logout-link:hover { text-decoration:underline; }
    .dropdown { position:relative; }
    .dropdown-menu { display:none; position:absolute; right:0; top:45px; background:white; box-shadow:0 2px 10px rgba(0,0,0,0.15); border-radius:8px; width:160px; padding:8px 0; z-index:1001; }
    .dropdown-menu a { display:block; padding:10px 20px; text-decoration:none; color:#3c4043; font-size:14px; }
    .dropdown-menu a:hover { background-color:#f1f3f4; }
</style>
<script>
    function togglePlusMenu() {
        const menu = document.getElementById('plusDropdown');
        menu.style.display = menu.style.display === 'block' ? 'none' : 'block';
    }
    document.addEventListener('click', function(event) {
        const menu = document.getElementById('plusDropdown');
        if (menu && !event.target.closest('.nav-right .dropdown')) {
            menu.style.display = 'none';
        }
    });
</script>

<style>
.gc-noti-wrap{position:relative}
.gc-noti-wrap [hidden]{display:none!important}
.gc-noti-panel{position:fixed;right:20px;top:60px;width:380px;max-width:calc(100vw - 24px);background:#fff;border:1px solid #dadce0;border-radius:16px;box-shadow:0 8px 30px #20212426;z-index:1100;color:#202124;overflow:hidden}
.gc-noti-head,.gc-noti-tools{display:flex;align-items:center;justify-content:space-between;padding:14px 16px;gap:8px}
.gc-noti-head strong{font-size:19px}.gc-noti-tools{justify-content:flex-end;padding-top:0;border-bottom:1px solid #e8eaed}
.gc-noti-panel button{cursor:pointer;border:0;background:transparent;color:#0b57d0;font-size:13px;padding:6px 8px;border-radius:8px}
.gc-noti-panel button:hover{background:#e8f0fe}.gc-noti-list{max-height:min(460px,65vh);overflow:auto}
.gc-noti-row{display:flex;width:100%;text-align:left;gap:12px;padding:14px 16px!important;border-bottom:1px solid #e8eaed!important;border-radius:0!important;color:#202124!important}
.gc-noti-row.unread{background:#edf4ff}.gc-noti-icon{flex:none;width:34px;height:34px;border-radius:50%;background:#d3e3fd;display:grid;place-items:center}
.gc-noti-text{min-width:0;flex:1;overflow-wrap:anywhere}.gc-noti-text strong,.gc-noti-text span,.gc-noti-text small{display:block}.gc-noti-text span{margin:4px 0;color:#3c4043}.gc-noti-text small{color:#5f6368}.gc-noti-dot{background:#0b57d0;width:8px;height:8px;border-radius:50%;flex:none;margin-top:6px}.gc-noti-empty{padding:36px 20px;text-align:center;color:#5f6368;line-height:1.6}
@media(max-width:600px){.gc-noti-panel{position:fixed;right:12px;top:64px}}
</style>
<script>
(function(){
    const wrap=document.getElementById('gcNotiWrap');
    if(!wrap || wrap.dataset.ready) return;
    wrap.dataset.ready='1';
    const ctx=wrap.dataset.context, base=ctx+'/classroom/notifications/api';
    const bell=document.getElementById('gcNotiBell'), panel=document.getElementById('gcNotiPanel');
    const badge=document.getElementById('gcNotiBadge'), list=document.getElementById('gcNotiList'), all=document.getElementById('gcNotiAll');
    let busy=false, writing=false, signature=null;
    function positionPanel(){const rect=bell.getBoundingClientRect();const width=Math.min(380,window.innerWidth-24);panel.style.right=Math.max(12,Math.min(window.innerWidth-rect.right,window.innerWidth-width-12))+'px';panel.style.top=(rect.bottom+8)+'px';}
    function close(){panel.hidden=true;bell.setAttribute('aria-expanded','false');}
    async function request(url,options){
        const r=await fetch(url,Object.assign({credentials:'same-origin',cache:'no-store'},options));
        if(r.status===401){location.replace(ctx+'/login');throw new Error('Session expired');}
        if(!r.ok) throw new Error('Notification request failed');
        return r;
    }
    function node(tag,cls,value){const e=document.createElement(tag);if(cls)e.className=cls;if(value!==undefined)e.textContent=value;return e;}
    function target(link){try{const p=String(link||'/classroom/dashboard');const u=new URL(ctx+(p.startsWith('/')?p:'/'+p),location.origin);if(u.origin===location.origin && u.pathname.startsWith(ctx+'/classroom/'))return u.href;}catch(e){}return ctx+'/classroom/dashboard';}
    function render(data){
        const count=Number(data.unreadCount)||0;badge.hidden=count===0;badge.textContent=count>99?'99+':String(count);all.disabled=count===0;
        const rows=data.notifications||[], next=JSON.stringify(rows);if(next===signature)return;signature=next;
        list.replaceChildren();
        if(!rows.length){list.append(node('div','gc-noti-empty','🔔 No notifications yet. Notifications are shown for 7 days.'));return;}
        const icons={ANNOUNCEMENT:'📢',MATERIAL:'📚',ASSIGNMENT:'📋',QUIZ:'📝',QUESTION:'❓',GRADE:'🎓',GRADE_RETURNED:'🎓',CLASSWORK:'📋',SUBMISSION:'📋',DUE_DATE_UPDATED:'📅',PRIVATE_COMMENT:'💬',QUIZ_SUBMITTED:'📝',QUESTION_ANSWERED:'💬',STUDENT_UNENROLLED:'👤'};
        rows.forEach(n=>{
            const row=node('button','gc-noti-row'+(n.read?'':' unread'));row.type='button';
            const text=node('div','gc-noti-text');text.append(node('strong','',n.title||'Notification'),node('span','',n.message||''));
            const date=n.createdAt==null?new Date(NaN):new Date(n.createdAt);text.append(node('small','',Number.isNaN(date.getTime())?'':date.toLocaleString()));
            row.append(node('span','gc-noti-icon',icons[n.type]||'🔔'),text);if(!n.read)row.append(node('span','gc-noti-dot'));
            row.addEventListener('click',async()=>{if(writing)return;writing=true;try{if(!n.read)await request(base+'/read',{method:'POST',body:new URLSearchParams({notificationId:String(n.notificationId)})});location.assign(target(n.link));}catch(e){signature=null;list.replaceChildren(node('div','gc-noti-empty','Unable to open notification. Please try again.'));}finally{writing=false;}});list.append(row);
        });
    }
    async function refresh(){if(busy||writing)return;busy=true;try{render(await (await request(base)).json());}catch(e){signature=null;list.replaceChildren(node('div','gc-noti-empty','Unable to load notifications. Please try again.'));}finally{busy=false;}}
    bell.addEventListener('click',()=>{if(!panel.hidden){close();return;}positionPanel();panel.hidden=false;bell.setAttribute('aria-expanded','true');refresh();});
    document.getElementById('gcNotiClose').addEventListener('click',close);
    document.addEventListener('click',e=>{if(!wrap.contains(e.target))close();});
    document.addEventListener('keydown',e=>{if(e.key==='Escape'&&!panel.hidden){close();bell.focus();}});
    all.addEventListener('click',async()=>{if(writing)return;writing=true;try{await request(base+'/read-all',{method:'POST'});}catch(e){signature=null;list.replaceChildren(node('div','gc-noti-empty','Unable to mark notifications as read.'));}finally{writing=false;refresh();}});
    window.addEventListener('resize',()=>{if(!panel.hidden)positionPanel();});
    refresh();setInterval(()=>{if(!document.hidden)refresh();},5000);document.addEventListener('visibilitychange',()=>{if(!document.hidden)refresh();});
})();
</script>




