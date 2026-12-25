<div class="header theme-accent theme-contrast fw-bolder fs-lg border ps-8 py-2 mt-0">Automate Resume Analyser</div>

<div class="nav-bar theme-accent mt-5 mb-10">
    <nav class="site-nav">

        <button type="button" id="nav-toggle" class="nav-toggle" aria-label="Menu" aria-expanded="false"
            aria-controls="nav-menu">
            <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 6h16M4 12h16M4 18h16" />
            </svg>
        </button>

        <ul id="nav-menu" class="nav-bar-ul nav nav-pills nav-menu">
            <li class="nav-item"><a class="nav-link" href="#">Home</a></li>
            <li class="nav-item">
                <button type="button" class="nav-link" id="history-btn" data-action="history"
                    data-verified="${historyVerified}">History</button>
            </li>
            <li class="nav-item">
                <button type="button" class="nav-link contact-us" data-bs-toggle="dialog"
                    data-bs-target="#contact-dialog" data-bs-backdrop="static">
                    Contact
                </button>
            <li class="nav-item">
                <button type="button" class="nav-link about-us" data-bs-toggle="dialog" data-bs-target="#about-dialog"
                    data-bs-backdrop="static">About</button>
            </li>
            <li class="nav-item recent-result" hidden>
                <button type="button" class="nav-link see-recent-result" data-action="recent">See recent
                    result</button>
            </li>
        </ul>

        <div class="nav nav-pills nav-actions p-0">
            <button type="button" class="nav-link" id="signin-btn" data-action="signin" ${historyVerified ? 'hidden'
                : '' }>Sign In</button>
            <button type="button" class="nav-link" id="signout-btn" data-action="signout" ${historyVerified ? ''
                : 'hidden' }>Sign Out</button>
        </div>
    </nav>
</div>