<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <div class="form-wrap mx-auto">
        <div class="card card-1 theme-accent theme-contrast shadow">
            <div class="card-header">Resume Analyzer</div>

            <div class="card-body">
                <form class="analyse-form" method="post" enctype="multipart/form-data" action="resume_analyse.do"
                    data-locked="${historyVerified}">
                    <div class="form-cols">
                        <div class="half">
                            <div class="mb-8 d-flex">
                                <label class="fst-italic fg-accent me-6" for="saveResultSwitch">Save the analyse result
                                    to
                                    your email</label>
                                <div class="switch">
                                    <input class="save-result" type="checkbox" id="saveResultSwitch" role="switch"
                                        switch checked ${historyVerified ? 'disabled' : '' }>
                                </div>
                            </div>

                            <div class="form-floating mb-5">
                                <label class="fg-accent" for="email">Email address</label>
                                <input type="email" class="form-field form-control shadow" id="email" name="email"
                                    placeholder="name@example.com" required value="<c:out value='${lockedEmail}' />"
                                    ${historyVerified ? 'disabled' : '' }>
                                <p class="invalid-feedback mb-0">Please provide a valid email address.</p>
                            </div>

                            <div class="form-floating mb-5">
                                <label class="fg-accent" for="companyName">Company name</label>
                                <input type="text" class="form-field form-control shadow" id="companyName"
                                    name="companyName" placeholder="Company name" required>
                                <p class="invalid-feedback">Please provide a valid company name.</p>
                            </div>

                            <div class="form-floating">
                                <label class="fg-accent" for="jobTitle">Job title</label>
                                <input type="text" class="form-field form-control shadow" id="jobTitle" name="jobTitle"
                                    placeholder="Job title" required>
                                <p class="invalid-feedback">Please provide a valid job title.</p>
                            </div>
                        </div>

                        <div class="vr"></div>

                        <div class="half">
                            <div class="input-control mb-5">
                                <input id="resume" name="resume" type="file" accept=".pdf" required hidden>

                                <label for="resume"
                                    class="upload-resume-box form-field form-control shadow d-flex justify-content-between align-items-center">
                                    <span id="resumeFileName" class="text-muted fg-accent text-truncate">Upload your
                                        resume
                                        (PDF)</span>
                                    <span class="btn-solid theme-accent px-3">Browse</span>
                                </label>

                                <p class="invalid-feedback">Please upload a resume.</p>
                            </div>

                            <div class="form-floating desc-floating mb-5">
                                <label class="fg-accent" for="description">Job description...</label>
                                <textarea class="form-field form-control shadow" placeholder="Job description..."
                                    id="description" name="description" required></textarea>
                                <p class="invalid-feedback">Please provide a valid job description.</p>
                            </div>

                            <div
                                class="recaptcha-box border d-flex justify-content-center shadow rounded-6 py-4 gap-6 bg-white">
                                <div>
                                    <img class="lock-img" src="static/media/image/lock_1.png" alt="">
                                    <p class="security-check">Security check</p>
                                </div>
                                <div class="g-recaptcha" data-sitekey="6Le1FiguAAAAAGr_3iYVczK5Xd8ZZvBElG6IgnfM"
                                    data-callback="recaptchaVerification"></div>
                            </div>
                        </div>
                    </div>
                    <button type="button" class="analyse_btn btn-solid theme-accent mt-8 col-12 px-12">Analyse</button>
                </form>
            </div>
        </div>

        <div class="card card-2 d-none flex-column justify-content-center align-items-center">
            <div class="fg-accent fs-xl">Analysing</div>
            <div class="spinner-container">
                <div class="spinner-grow bg-accent text-primary sequence-spinner" role="status"></div>
                <div class="spinner-grow bg-accent text-primary sequence-spinner" role="status"></div>
                <div class="spinner-grow bg-accent text-primary sequence-spinner" role="status"></div>
                <div class="spinner-grow bg-accent text-primary sequence-spinner" role="status"></div>
                <div class="spinner-grow bg-accent text-primary sequence-spinner" role="status"></div>
            </div>
        </div>
    </div>