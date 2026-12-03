<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <div class="header theme-accent theme-contrast fw-bolder fs-lg border ps-8 py-2 mt-0">Automate Resume Analyser</div>
    <div class="nav-bar nav-1 nav-overflow theme-accent theme-contrast d-flex justify-content-center mt-5 mb-10 border-danger"
        data-bs-toggle="nav-overflow">
        <ul class="nav-bar-ul nav nav-pills border shadow">
            <li class="nav-item nav-overflow-keep">
                <a class="nav-link" href="#">Home</a>
            </li>

            <li class="nav-item">
                <button class="nav-link" type="button" id="history-btn"
                    data-verified="${historyVerified}">History</button>
            </li>

            <li class="nav-item">
                <a class="nav-link" href="#">Contact</a>
            </li>

            <li class="nav-item">
                <a class="nav-link" href="#">About</a>
            </li>

            <li class="nav-item theme_slider bg-accent ms-auto me-10">
                <button type="button" class="slider bg-white" aria-label="Toggle theme"></button>
                <img class="day_img" src="static/media/image/sun.png" alt="">
            </li>

            <li class="nav-item recent-result" hidden>
                <button type="button" class="nav-link see-recent-result">See recent result</button>
            </li>

            <li class="nav-item">
                <button type="button" class="nav-link" id="signin-btn" ${historyVerified ? 'hidden' : '' }>Sign
                    In</button>
                <button type="button" class="nav-link" id="signout-btn" ${historyVerified ? '' : 'hidden' }>Sign
                    Out</button>
            </li>
        </ul>
    </div>