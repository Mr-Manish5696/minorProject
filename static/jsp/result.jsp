<template id="resultTemplate">

    <!-- Hero: naam, role aur match score -->
    <section class="r-hero">
        <div class="r-hero-main">
            <div class="r-avatar" data-field="avatar" aria-hidden="true">?</div>
            <div class="r-hero-text">
                <h2 class="r-name" data-field="name">Candidate</h2>
                <p class="r-role">
                    <span data-field="jobTitle"></span>
                    <span class="r-at">at</span>
                    <span data-field="companyName"></span>
                </p>
            </div>
        </div>

        <div class="r-score" data-field="ring" role="img" aria-label="Match score">
            <div class="r-score-inner">
                <strong data-field="scoreText">0%</strong>
                <span data-field="scoreLabel">Match</span>
            </div>
        </div>
    </section>

    <!-- Contact -->
    <section class="r-section" data-field="profileCard">
        <h3 class="r-title">Contact</h3>
        <div class="profile-list" data-field="profile"></div>
    </section>

    <!-- Summary -->
    <section class="r-section">
        <h3 class="r-title">Summary</h3>
        <p class="r-summary" data-field="summary"></p>
    </section>

    <!-- Matching / Missing skills -->
    <div class="result-grid">
        <section class="r-section">
            <h3 class="r-title">Matching skills</h3>
            <div class="skill-list" data-list="matching_skills" data-badge="theme-success" data-empty-type="invalid"
                data-empty-text="No matching skills found with the job description.">
            </div>
        </section>
        <section class="r-section">
            <h3 class="r-title">Missing skills</h3>
            <div class="skill-list" data-list="missing_skills" data-badge="theme-danger" data-empty-type="valid"
                data-empty-text="Great! No missing skills. This resume covers everything required.">
            </div>
        </section>
    </div>

    <!-- All skills -->
    <section class="r-section">
        <h3 class="r-title">All skills found in resume</h3>
        <div class="skill-list" data-list="skills" data-badge="theme-secondary"></div>
    </section>

    <!-- Experience -->
    <section class="r-section">
        <h3 class="r-title">Experience</h3>
        <div class="edu-list" data-field="experience"></div>
    </section>

    <!-- Education -->
    <section class="r-section">
        <h3 class="r-title">Education</h3>
        <div class="edu-list" data-field="education"></div>
    </section>
</template>

<dialog class="dialog dialog-xl dialog-scrollable bg-accent" id="staticBackdropDialog"
    aria-labelledby="staticBackdropDialogLabel">
    <div class="dialog-header fg-white">
        <h1 class="dialog-title" id="staticBackdropDialogLabel">Resume Analysed Result</h1>
        <button type="button" class="btn-close" data-bs-dismiss="dialog" aria-label="Close"></button>
    </div>
    <div class="dialog-body result-body p-4 rounded-bottom-6"></div>
</dialog>