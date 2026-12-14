<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    response.setHeader("Cache-Control",
        "no-cache, no-store, must-revalidate");

    response.setHeader("Pragma", "no-cache");

    response.setDateHeader("Expires", 0);
%>

<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Login - Google Classroom</title>
        <style>
            * {
                box-sizing:border-box;
            }
            body {
                margin:0;
                min-height:100vh;
                background:#f0f5fc;
                color:#202124;
                font-family:Arial,sans-serif;
                display:flex;
                flex-direction:column;
                padding:32px clamp(20px,5vw,76px);
            }
            .top {
                display:flex;
                align-items:center;
                justify-content:space-between;
                gap:16px;
            }
            .brand {
                display:flex;
                align-items:center;
                gap:12px;
                font-size:24px;
                font-weight:700;
                color:#174ea6;
            }
            .brand-icon {
                width:44px;
                height:44px;
                border-radius:13px;
                background:#0b57d0;
                display:grid;
                place-items:center;
            }
            .tagline,footer {
                color:#5f6368;
                font-size:14px;
            }
            .layout {
                width:100%;
                max-width:1120px;
                margin:auto;
                display:grid;
                grid-template-columns:1fr 1fr;
                gap:24px;
                padding:32px 0;
                align-items:stretch;
            }
            .card,.visual {
                border-radius:26px;
                padding:clamp(28px,4vw,60px);
                display:flex;
                flex-direction:column;
                justify-content:center;
            }
            .card {
                background:#fff;
                border:1px solid #e4eaf4;
                box-shadow:0 12px 40px #174ea609;
            }
            .eyebrow {
                color:#0b57d0;
                font-size:12px;
                font-weight:700;
                letter-spacing:1.6px;
                text-transform:uppercase;
            }
            h1 {
                font-size:clamp(28px,3vw,40px);
                letter-spacing:-1.2px;
                margin:12px 0 8px;
            }
            .subtitle {
                color:#5f6368;
                line-height:1.6;
                margin:0 0 28px;
            }
            .form-group {
                margin-bottom:18px;
            }
            label {
                display:block;
                font-size:14px;
                font-weight:600;
                margin-bottom:8px;
                color:#344054;
            }
            .field {
                position:relative;
            }
            .field svg {
                position:absolute;
                left:15px;
                top:50%;
                transform:translateY(-50%);
                pointer-events:none;
                color:#0b57d0;
            }
            .field input {
                width:100%;
                padding:15px 14px 15px 45px;
                border:1px solid #d8e2f1;
                border-radius:12px;
                background:#f7f9fd;
                color:#202124;
                font:inherit;
                min-height:52px;
                transition:border-color .2s,box-shadow .2s;
            }
            .field input:focus {
                outline:none;
                border-color:#0b57d0;
                box-shadow:0 0 0 3px #d3e3fd;
            }
            .field input::placeholder {
                color:#788596;
            }
            button {
                width:100%;
                border:0;
                background:#0b57d0;
                color:white;
                padding:15px;
                border-radius:12px;
                font:600 16px Arial,sans-serif;
                cursor:pointer;
                transition:background .2s,box-shadow .2s;
            }
            button:hover {
                background:#0848b2;
                box-shadow:0 5px 15px #0b57d026;
            }
            button:focus-visible,a:focus-visible {
                outline:3px solid #a8c7fa;
                outline-offset:3px;
            }
            .link {
                text-align:center;
                margin-top:24px;
                font-size:14px;
                color:#5f6368;
                line-height:1.7;
            }
            .link a {
                color:#0b57d0;
                font-weight:600;
                text-decoration:none;
            }
            .link a:hover {
                text-decoration:underline;
            }
            .error,.success {
                font-size:14px;
                line-height:1.5;
                padding:12px 14px;
                border-radius:10px;
                margin:0 0 20px;
                overflow-wrap:anywhere;
            }
            .error {
                background:#fce8e6;
                color:#b3261e;
                border:1px solid #fad2cf;
            }
            .success {
                background:#e6f4ea;
                color:#137333;
                border:1px solid #ceead6;
            }
            .visual {
                background:linear-gradient(145deg,#1967d2,#0b57d0 60%,#0845ac);
                color:white;
                overflow:hidden;
                position:relative;
                min-height:480px;
            }
            .visual>svg {
                width:100%;
                max-width:350px;
                align-self:center;
                margin:0 0 26px;
            }
            .visual h2 {
                font-size:clamp(26px,3vw,38px);
                line-height:1.18;
                letter-spacing:-.8px;
                margin:0 0 14px;
            }
            .visual p {
                color:#e1ecff;
                line-height:1.7;
                margin:0;
                max-width:360px;
            }
            .visual .eyebrow {
                color:#d3e3fd;
                margin-bottom:12px;
            }
            .dots {
                display:flex;
                gap:6px;
                margin-top:28px;
            }
            .dots span {
                width:8px;
                height:8px;
                background:#83aef0;
                border-radius:50%;
            }
            .dots .active {
                width:24px;
                background:white;
                border-radius:8px;
            }
            footer {
                text-align:center;
                padding:8px 0;
                line-height:1.6;
            }
            @media(max-width:760px) {
                body {
                    padding:22px 16px;
                }
                .layout {
                    grid-template-columns:1fr;
                    max-width:480px;
                    gap:16px;
                    padding:24px 0;
                }
                .visual {
                    min-height:0;
                    padding:28px;
                }
                .visual>svg {
                    max-width:180px;
                    margin-bottom:18px;
                }
                .visual h2 {
                    font-size:25px;
                }
                .tagline {
                    display:none;
                }
                .card {
                    padding:28px 24px;
                }
                .brand {
                    font-size:21px;
                }
            }
            @media(prefers-reduced-motion:reduce) {
                * {
                    transition:none!important;
                }
            }
        </style>
    </head>
    <body>
        <header class="top">
            <div class="brand">
                <span class="brand-icon">
                    <svg aria-hidden="true" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="1.7" stroke-linejoin="round">
                        <path d="m2 9 10-5 10 5-10 5zM6 11v6c4 3 8 3 12 0v-6M22 9v7"/>
                    </svg>
                </span>
                Classroom
            </div>
            <span class="tagline">Learn without limits.</span>
        </header>
        <main class="layout">
            <section class="card" aria-labelledby="auth-heading">
                <span class="eyebrow">Classroom portal</span>
                <h1 id="auth-heading">Welcome back!</h1>
                <p class="subtitle">Sign in to your learning space.</p>
                <c:if test="${not empty error}">
                    <div class="error" role="alert">
                        <c:out value="${error}"/>
                    </div>
                </c:if>
                <c:if test="${param.registered == 'success'}">
                    <div class="success" role="status">Registration successful! Please login with your new account.</div>
                </c:if>

              <form action="login" method="post"
      id="loginForm" autocomplete="off">
                    <div class="form-group">
                        <label for="email">Email address</label>
                        <div class="field">
                            <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="3" y="5" width="18" height="14" rx="2"/>
                                <path d="m3 7 9 6 9-6"/>
                            </svg>
                            <input id="email"
       type="email"
       name="email"
       placeholder="Enter your email"
       autocomplete="off"
       required />
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="password">Password</label>
                        <div class="field">
                            <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="5" y="10" width="14" height="11" rx="2"/>
                                <path d="M8 10V7a4 4 0 0 1 8 0v3"/>
                            </svg>
                          <input id="password"
       type="password"
       name="password"
       placeholder="Enter your password"
       autocomplete="off"
       required />
                        </div>
                    </div>
                    <button type="submit">Sign in</button>
                </form>
                <div class="link">
                    Don't have an account?
                    <a href="register">Register</a>
                </div>
            </section>
            <section class="visual" aria-label="About Classroom">
                <svg aria-hidden="true" viewBox="0 0 260 230" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="130" cy="112" r="98" fill="#286dd9"/>
                    <circle cx="130" cy="112" r="78" fill="#4384e6"/>
                    <g transform="rotate(-8 118 95)">
                        <rect x="40" y="42" width="160" height="115" rx="12" fill="white"/>
                        <rect x="53" y="56" width="134" height="18" rx="5" fill="#d3e3fd"/>
                        <rect x="54" y="85" width="15" height="15" rx="4" fill="#e8f0fe"/>
                        <path d="M57 92 l4 4 l6 -7" stroke="#0b57d0" stroke-width="2" fill="none"/>
                        <rect x="79" y="90" width="96" height="6" rx="3" fill="#a8c7fa"/>
                        <rect x="54" y="105" width="15" height="15" rx="4" fill="#e8f0fe"/>
                        <path d="M57 112 l4 4 l6 -7" stroke="#0b57d0" stroke-width="2" fill="none"/>
                        <rect x="79" y="110" width="86" height="6" rx="3" fill="#a8c7fa"/>
                        <rect x="54" y="125" width="15" height="15" rx="4" fill="#e8f0fe"/>
                        <path d="M57 132 l4 4 l6 -7" stroke="#0b57d0" stroke-width="2" fill="none"/>
                        <rect x="79" y="130" width="76" height="6" rx="3" fill="#a8c7fa"/>
                    </g>
                    <g transform="rotate(9 194 160)">
                        <rect x="156" y="120" width="78" height="87" rx="10" fill="#c2e7ff"/>
                        <rect x="168" y="133" width="54" height="8" rx="3" fill="#0b57d0"/>
                        <path d="M170 185V169 M186 185V157 M202 185V147 M218 185V153" stroke="#4285f4" stroke-width="10" stroke-linecap="round"/>
                    </g>
                    <circle cx="44" cy="173" r="24" fill="white"/>
                    <path d="M33 173l8 8 15-17" stroke="#188038" stroke-width="4" fill="none" stroke-linecap="round"/>
                    <path d="M216 25V45 M206 35H226 M22 67V81 M15 74H29" stroke="#c2e7ff" stroke-width="3" stroke-linecap="round"/>
                </svg>
                <span class="eyebrow">Your digital classroom</span>
                <h2>Make every lesson count.</h2>
                <p>Your classrooms, assignments and learning progress — all in one place.</p>
            </section>
        </main>
      
        <footer>Classroom · Your digital learning space</footer>
   <script>
    window.addEventListener("pageshow", function () {

        document.getElementById("loginForm").reset();

        document.getElementById("email").value = "";

        document.getElementById("password").value = "";

    });
</script>
    </body>
</html>




