<template id="resultTemplate">
    <div class="card shadow mb-4" data-field="profileCard">
        <div class="card-header bg-subtle-accent">Candidate details</div>
        <div class="card-body profile-list" data-field="profile"></div>
    </div>

    <div class="card shadow mb-4">
        <div class="card-header bg-subtle-accent">Applied for</div>
        <div class="card-body profile-list">
            <div class="profile-item">
                <span class="profile-label">Company</span>
                <span class="profile-value" data-field="companyName"></span>
            </div>
            <div class="profile-item">
                <span class="profile-label">Job title</span>
                <span class="profile-value" data-field="jobTitle"></span>
            </div>
        </div>
    </div>

    <div class="card shadow mb-4">
        <div class="card-header bg-subtle-accent">Match score</div>
        <div class="card-body">
            <div class="progress score-progress bg-secondary">
                <div class="progress-bar" data-field="bar" role="progressbar"></div>
            </div>
        </div>
    </div>

    <div class="card shadow mb-4">
        <div class="card-header bg-subtle-accent">Summary</div>
        <div class="card-body bg-muted">
            <p class="mb-0" data-field="summary"></p>
        </div>
    </div>

    <div class="result-grid mb-4">
        <div class="card shadow">
            <div class="card-header bg-subtle-accent">Matching skills</div>
            <div class="card-body skill-list" data-list="matching_skills" data-badge="theme-success"
                data-empty-type="invalid" data-empty-text="No matching skills found with the job description.">
            </div>
        </div>
        <div class="card shadow">
            <div class="card-header bg-subtle-accent">Missing skills</div>
            <div class="card-body skill-list" data-list="missing_skills" data-badge="theme-danger"
                data-empty-type="valid"
                data-empty-text="Great! No missing skills. This resume covers everything required.">
            </div>
        </div>
    </div>

    <div class="card shadow mb-4">
        <div class="card-header bg-subtle-accent">All skills found in resume</div>
        <div class="card-body skill-list" data-list="skills" data-badge="theme-secondary"></div>
    </div>

    <div class="card shadow mb-4">
        <div class="card-header bg-subtle-accent">Experience</div>
        <div class="card-body edu-list" data-field="experience"></div>
    </div>

    <div class="card shadow">
        <div class="card-header bg-subtle-accent">Education</div>
        <div class="card-body edu-list" data-field="education"></div>
    </div>
</template>

<dialog class="dialog dialog-xl dialog-scrollable bg-accent" id="staticBackdropDialog"
    aria-labelledby="staticBackdropDialogLabel">
    <div class="dialog-header fg-white">
        <h1 class="dialog-title" id="staticBackdropDialogLabel">Resume Analysed Result</h1>
        <button type="button" class="btn-close" data-bs-dismiss="dialog" aria-label="Close"></button>
    </div>
    <div class="dialog-body result-body p-4 bg-white rounded-bottom-6"></div>
</dialog>
