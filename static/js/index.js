const $ = (sel) => document.querySelector(sel);

/* ===================== Elements ===================== */
const mainContainer = $('.main_container');

const navBar = $('.site-nav');
const navToggle = $('#nav-toggle');
const navMenu = $('#nav-menu');

const aboutDialog = $('#about-dialog');
const aboutDialogBody = $('.about-body');
const aboutCloseBtn = $('.about-close');

const contactRequest = $('.contact-request');

const signinBtn = $('#signin-btn');
const signoutBtn = $('#signout-btn');
const invokerDialog = $('#invokerDialog');
const invokerDrawer = $('#invokerDrawer');
const flipCard = $('.flip-card');
const flipFront = $('.flip-front');
const flipBack = $('.flip-back');
const signInEmail = $('.signin-email');
const OTP = $('.otp');
const otpError = $('.otp-error');
const sendOTPBtn = $('.sent-otp-btn');
const verifyBtn = $('#verify-otp-btn');
const resendBtn = $('.resend-btn');
const changeEmailBtn = $('.change-email-btn');
const timer = $('.timer');
const timerBox = $('.timer-box');

const historyList = $('.history-list');
const historyBtn = $('#history-btn');
const noResult = $('.no-result');

const resultDialog = $('#staticBackdropDialog');
const dialogBody = $('.result-body');
const recentResultBox = $('.recent-result');
const seeRecentBtn = $('.see-recent-result');

const cardBody = $('.card-1 .card-body');
const card_2 = $('.card-2');
const analyseForm = $('.analyse-form');
const analyseBtn = $('.analyse_btn');
const formFields = document.querySelectorAll('.form-field');
const companyField = $('#companyName');
const jobTitleField = $('#jobTitle');
const descriptionField = $('#description');
const email = $('#email');
const saveResult = $('.save-result');
const resume = $('#resume');
const uploadBox = $('.upload-resume-box');
const resumeFileName = $('#resumeFileName');
const recaptchaBox = $('.recaptcha-box');
const lockImg = $('.lock-img');
const securityCheck = $('.security-check');

/* ===================== Constants ===================== */
const OTP_MESSAGES = {
    false: 'Wrong code. Please try again.',
    expired: 'Code expired. Please resend a new OTP.',
    locked: 'Too many wrong attempts. Please resend a new OTP.'
};

const EMAIL_RE = /^[\w.+-]+@([\w-]+\.)+[\w-]{2,}$/;
const RULES = {
    companyName: /^[A-Za-z ]{2,40}$/,
    jobTitle: /^[A-Za-z ]{2,40}$/,
    description: /^[\s\S]{2,40000}$/,
    email: EMAIL_RE
};

const DOT = '\u00B7';

const EDU_STYLE = {
    Degree: { label: 'Degree', theme: 'theme-primary' },
    Diploma: { label: 'Diploma', theme: 'theme-accent' },
    Other: { label: 'Other', theme: 'theme-inverse' }
};
const EDU_ORDER = { Degree: 0, Diploma: 1, Other: 2 };

const SCORE_LABEL = { high: 'Strong match', mid: 'Fair match', low: 'Low match' };
const SCORE_COLORS = { // [background, border, text]
    high: ['#e8f7ee', '#2e9e5b', '#14532d'],
    mid: ['#fff6dd', '#e0a100', '#664500'],
    low: ['#fdeaea', '#d64545', '#7f1d1d']
};

/* ===================== State ===================== */
const valid = { companyName: false, jobTitle: false, description: false, email: false };

let recaptchaValidation = false;
let lastResult = null;
let countdown;
let emailLocked = analyseForm.dataset.locked === 'true';
let historyVerified = historyBtn.dataset.verified === 'true';
let afterVerify = 'none';

/* ===================== NavBar ===================== */
function setNavOpen(open) {
    navMenu.classList.toggle('open', open);
    navToggle.setAttribute('aria-expanded', open);
}

document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') setNavOpen(false);
});

navToggle.addEventListener('click', () => setNavOpen(!navMenu.classList.contains('open')));

document.addEventListener('click', (e) => {
    if (e.target.closest('#nav-toggle')) return;
    if (!e.target.closest('#nav-menu') || e.target.closest('#nav-menu .nav-link')) setNavOpen(false);
});

/* ===================== About Us ===================== */
function resetAboutScroll() {
    aboutDialog.scrollTop = 0;
    aboutDialogBody.scrollTop = 0;
}

aboutCloseBtn.addEventListener('click', () => {
    resetAboutScroll();
});

/* ===================== Contact Us ===================== */
async function showToast(message, type) {
    const { Toast } = await import(
        "https://cdn.jsdelivr.net/npm/bootstrap@6.0.0-alpha.1/dist/js/bootstrap.bundle.min.js"
    );
    const el = document.getElementById("contactToast");
    el.classList.remove("theme-success", "theme-danger");
    el.classList.add("theme-" + type);
    document.getElementById("contactToastBody").textContent = message;
    Toast.getOrCreateInstance(el).show();
}

contactRequest.addEventListener("submit", async (e) => {
    e.preventDefault();

    const form = e.target;
    const btn = form.querySelector("button[type=submit]");
    btn.disabled = true;

    try {
        const response = await fetch(form.getAttribute("action"), {
            method: "POST",
            body: new URLSearchParams(new FormData(form))
        });
        if (!response.ok) throw new Error("Status " + response.status);

        form.reset();
        await showToast("Message Sended", "success");
    } catch (err) {
        console.error(err);
        await showToast("Message not sended", "danger");
    } finally {
        btn.disabled = false;
    }
});

/* ===================== Helpers ===================== */
async function postText(url, params) {
    const resp = await fetch(url, { method: 'POST', body: new URLSearchParams(params) });
    if (!resp.ok) throw new Error('Server returned ' + resp.status);
    return (await resp.text()).trim();
}

function make(tag, className, text) {
    const el = document.createElement(tag);
    if (className) el.className = className;
    if (text) el.textContent = text;
    return el;
}

const asList = (v) => Array.isArray(v) ? v : [];
const clean = (v) => (v == null || String(v).trim().toLowerCase() === 'null') ? '' : String(v).trim();
const clampScore = (v) => Math.min(100, Math.max(0, Number(v) || 0));
const initials = (name) => name.split(/\s+/).filter(Boolean).slice(0, 2).map(w => w[0].toUpperCase()).join('') || '?';
const scoreLevel = (score) => score >= 85 ? 'high' : score >= 35 ? 'mid' : 'low';

function setValidity(el, ok) {
    el.classList.toggle('is-valid', ok);
    el.classList.toggle('is-invalid', !ok);
    el.parentElement.querySelector('.invalid-feedback').classList.toggle('d-none', ok);
    valid[el.id] = ok;
}

function markInvalid(el) {
    el.classList.add('is-invalid', 'animation-shake');
    el.parentElement.querySelector('.invalid-feedback')?.classList.remove('d-none');
}

/* ===================== Form: email lock & save switch ===================== */
function lockEmail(address) {
    emailLocked = true;
    email.value = address;
    email.defaultValue = address;
    email.disabled = true;
    email.classList.remove('is-invalid', 'animation-shake');
    email.classList.add('is-valid');
    email.parentElement.querySelector('.invalid-feedback').classList.add('d-none');
    saveResult.checked = true;
    saveResult.defaultChecked = true;
    saveResult.disabled = true;
    valid.email = true;
}

function syncEmailField() {
    if (emailLocked) return;
    email.classList.remove('is-valid', 'is-invalid', 'animation-shake');
    email.parentElement.querySelector('.invalid-feedback').classList.add('d-none');

    if (saveResult.checked) {
        email.removeAttribute('disabled');
    } else {
        email.setAttribute('disabled', true);
        email.value = '';
        valid.email = false;
    }
}

saveResult.addEventListener('change', syncEmailField);

/* ===================== Form: validation ===================== */
formFields.forEach(field => field.addEventListener('input', () => {
    const rule = RULES[field.id];
    if (rule) setValidity(field, rule.test(field.value));
}));

resume.addEventListener('change', () => {
    const file = resume.files[0];
    resumeFileName.textContent = file ? file.name : 'Upload your resume (PDF)';
    resumeFileName.classList.toggle('text-muted', !file);
    uploadBox.classList.remove('is-invalid');
});

/* ===================== Form: reCAPTCHA ===================== */
function setSecurityState(ok) {
    lockImg.src = `static/media/image/lock_${ok ? 1 : 2}.png`;
    securityCheck.style.color = ok ? '#777' : 'red';
}

function resetCaptchaWidget() {
    try { grecaptcha.enterprise.reset(); } catch (e) { }
}

async function recaptchaVerification(token) {
    const ok = await postText('recaptcha_verify.do', { 'g-recaptcha-response': token })
        .then(t => t === 'true')
        .catch(() => false);

    setSecurityState(ok);

    if (!ok) {
        resetCaptchaWidget();
        return;
    }

    recaptchaValidation = true;
    recaptchaBox.classList.remove('border-subtle-danger');
    setTimeout(() => {
        recaptchaBox.style.transition = 'opacity 0.4s';
        recaptchaBox.style.opacity = 0;
        setTimeout(() => recaptchaBox.setAttribute('hidden', 'true'), 100);
    }, 400);
}

function resetRecaptchaUI() {
    recaptchaValidation = false;
    recaptchaBox.removeAttribute('hidden');
    recaptchaBox.style.transition = '';
    recaptchaBox.style.opacity = '';
    recaptchaBox.classList.remove('border-danger', 'border-subtle-danger', 'animation-shake');
    setSecurityState(true);
    resetCaptchaWidget();
}

/* ===================== Form: analyse ===================== */
analyseBtn.addEventListener('click', async () => {
    const ready = valid.companyName && valid.jobTitle && valid.description
        && (!saveResult.checked || valid.email)
        && resume.files.length !== 0 && recaptchaValidation;

    if (!ready) {
        if (!valid.companyName) markInvalid(companyField);
        if (!valid.jobTitle) markInvalid(jobTitleField);
        if (!valid.description) markInvalid(descriptionField);
        if (saveResult.checked && !valid.email) markInvalid(email);
        if (resume.files.length === 0) {
            uploadBox.classList.add('is-invalid', 'animation-shake');
            resume.parentElement.querySelector('.invalid-feedback').classList.remove('d-none');
        }
        if (!recaptchaValidation) {
            setSecurityState(false);
            recaptchaBox.classList.add('border-subtle-danger', 'animation-shake');
        }
        return;
    }

    analyseBtn.classList.add('disabled');
    analyseBtn.setAttribute('disabled', 'true');
    analyseBtn.textContent = 'Analysing...';
    card_2.classList.replace('d-none', 'd-flex');
    recaptchaBox.classList.remove('border-danger');

    try {
        const formData = new FormData(analyseForm);
        formData.append('timeZone', Intl.DateTimeFormat().resolvedOptions().timeZone);

        const res = await fetch(analyseForm.action, { method: 'POST', body: formData });
        if (!res.ok) throw new Error('Server returned ' + res.status);

        const data = await res.json();
        data.company_name = companyField.value.trim();
        data.job_title = jobTitleField.value.trim();

        lastResult = data;
        toggleRecentResult();
        dialogBody.replaceChildren(renderResult(data));

        setTimeout(() => {
            card_2.classList.replace('d-flex', 'd-none');
            analyseForm.reset();
        }, 1000);
    } catch (err) {
        card_2.classList.replace('d-flex', 'd-none');
        dialogBody.textContent = 'Something went wrong: ' + err.message;
        resetRecaptchaUI();
    } finally {
        openResultDialog();
        analyseBtn.textContent = 'Analyse';
        analyseBtn.classList.remove('disabled');
        analyseBtn.removeAttribute('disabled');
    }
});

analyseForm.addEventListener('reset', () => {
    Object.keys(valid).forEach(k => valid[k] = false);
    valid.email = emailLocked;

    [companyField, jobTitleField, descriptionField].forEach(f => {
        f.classList.remove('is-valid', 'is-invalid', 'animation-shake');
        f.parentElement.querySelector('.invalid-feedback').classList.add('d-none');
    });

    uploadBox.classList.remove('is-invalid', 'animation-shake');
    resume.parentElement.querySelector('.invalid-feedback').classList.add('d-none');

    resetRecaptchaUI();

    // reset event values saaf hone se pehle fire hota hai
    setTimeout(() => {
        resume.value = '';
        resumeFileName.textContent = 'Upload your resume (PDF)';
        resumeFileName.classList.add('text-muted');
        syncEmailField();
    }, 0);
});

/* ===================== Result: rendering ===================== */
function detectEduType(e) {
    const qualification = `${clean(e.degree)} ${clean(e.diploma)}`;

    if (/\b(diploma|iti|polytechnic)\b/i.test(qualification)) return 'Diploma';
    if (/\b(bachelor|master|doctor|ph\.?d|bca|mca|bba|mba|b\.?\s?tech|m\.?\s?tech|b\.?\s?e|b\.?\s?sc|m\.?\s?sc|b\.?\s?com|m\.?\s?com|b\.?\s?a|m\.?\s?a)\b/i
        .test(qualification)) return 'Degree';

    const aiType = clean(e.type).toLowerCase();
    if (aiType.includes('diploma')) return 'Diploma';
    if (aiType.includes('degree')) return 'Degree';

    if (/\b(iti|polytechnic)\b/i.test(clean(e.institution))) return 'Diploma';

    return 'Other';
}

function normalizeEdu(raw) {
    const e = (typeof raw === 'string') ? { degree: raw } : (raw || {});
    const type = detectEduType(e);

    let title = clean(e.degree) || clean(e.diploma);
    let field = clean(e.field_of_study);
    const institution = clean(e.institution);
    const year = clean(e.graduation_year ?? e.year);

    if (type === 'Diploma' && /\bITI\b/i.test(institution) && !/\b(ITI|diploma)\b/i.test(title)) {
        field = field || title;
        title = 'ITI';
    }

    if (field.toLowerCase() === title.toLowerCase()) field = '';

    return {
        type,
        title: title || 'Qualification',
        institution,
        meta: [field, year].filter(Boolean).join(` ${DOT} `)
    };
}

function normalizeExp(raw) {
    const e = (typeof raw === 'string') ? { role: raw } : (raw || {});
    return {
        role: clean(e.role),
        company: clean(e.company),
        duration: clean(e.duration),
        description: clean(e.description)
    };
}

function linkedInUrl(value) {
    if (/^https?:\/\//i.test(value)) return value;
    if (/^(www\.)?linkedin\.com\//i.test(value)) return 'https://' + value;
    return '';
}

function renderProfile(node, d) {
    const u = (Array.isArray(d.user_details) ? d.user_details[0] : d.user_details) || {};

    const mail = clean(u.email);
    const phone = clean(u.contact);
    const linkedIn = clean(u.linkedIn);

    const rows = [
        ['Email', mail, mail ? 'mailto:' + mail : ''],
        ['Phone', phone, phone ? 'tel:' + phone.replace(/[^\d+]/g, '') : ''],
        ['Location', clean(u.location), ''],
        ['LinkedIn', linkedIn, linkedInUrl(linkedIn)]
    ].filter(row => row[1]);

    const card = node.querySelector('[data-field="profileCard"]');
    const box = node.querySelector('[data-field="profile"]');
    if (!card || !box) return;

    if (rows.length === 0) {
        card.remove();
        return;
    }

    rows.forEach(([label, value, link]) => {
        const item = make('div', 'profile-item');
        item.append(make('span', 'profile-label', label));

        if (link) {
            const a = make('a', 'profile-value', value);
            a.href = link;
            if (link.startsWith('http')) {
                a.target = '_blank';
                a.rel = 'noopener noreferrer';
            }
            item.append(a);
        } else {
            item.append(make('span', 'profile-value', value));
        }
        box.append(item);
    });
}

function renderResult(d) {
    d = d || {};
    const node = document.getElementById('resultTemplate').content.cloneNode(true);
    const field = (name) => node.querySelector(`[data-field="${name}"]`);

    renderProfile(node, d);

    const user = (Array.isArray(d.user_details) ? d.user_details[0] : d.user_details) || {};
    const name = clean(user.name) || 'Candidate';
    field('name').textContent = name;
    field('avatar').textContent = initials(name);
    field('companyName').textContent = clean(d.company_name) || '-';
    field('jobTitle').textContent = clean(d.job_title) || '-';
    field('summary').textContent = clean(d.summary) || 'No summary available.';

    const score = clampScore(d.score);
    const level = scoreLevel(score);
    const ring = field('ring');
    ring.style.setProperty('--score', score);
    ring.classList.add('score-' + level);
    ring.setAttribute('aria-label', `Match score ${score}%`);
    field('scoreText').textContent = score + '%';
    field('scoreLabel').textContent = SCORE_LABEL[level];

    node.querySelectorAll('[data-list]').forEach(el => {
        const skills = asList(d[el.dataset.list]).map(clean).filter(Boolean);

        skills.forEach(skill => {
            el.append(make('span', `badge rounded-pill ${el.dataset.badge}`, skill));
        });

        if (skills.length === 0 && el.dataset.emptyText) {
            const type = el.dataset.emptyType === 'valid' ? 'valid-feedback' : 'invalid-feedback';
            el.append(make('div', `${type} d-block skill-feedback`, el.dataset.emptyText));
        }
    });

    const expList = node.querySelector('[data-field="experience"]');
    const expItems = asList(d.experience).map(normalizeExp).filter(x => x.role || x.company);

    if (expItems.length === 0) {
        expList.append(make('p', 'mb-0', 'No work experience found in this resume.'));
    }

    expItems.forEach(item => {
        const card = make('div', 'card edu-card shadow');
        const body = make('div', 'card-body');

        body.append(make('h6', 'mb-1', item.role || 'Role not mentioned'));
        if (item.company) body.append(make('p', 'mb-1', item.company));
        if (item.duration) body.append(make('p', 'mb-1 small', item.duration));
        if (item.description) body.append(make('p', 'mb-0 small', item.description));

        card.append(body);
        expList.append(card);
    });

    const eduList = node.querySelector('[data-field="education"]');
    const eduItems = asList(d.education)
        .map(normalizeEdu)
        .filter(x => x.title !== 'Qualification' || x.institution)
        .sort((a, b) => EDU_ORDER[a.type] - EDU_ORDER[b.type]);

    if (eduItems.length === 0) {
        eduList.append(make('p', 'mb-0', 'No education details found in this resume.'));
    }

    eduItems.forEach(item => {
        const style = EDU_STYLE[item.type];
        const card = make('div', 'card edu-card shadow');
        const body = make('div', 'card-body');

        const badgeWrap = make('div', 'edu-badge');
        badgeWrap.append(make('span', `badge rounded-pill ${style.theme}`, style.label));

        body.append(badgeWrap, make('h6', 'mt-2 mb-1', item.title));
        if (item.institution) body.append(make('p', 'mb-1', item.institution));
        if (item.meta) body.append(make('p', 'mb-0 small', item.meta));

        card.append(body);
        eduList.append(card);
    });

    return node;
}

/* ===================== Result: dialog ===================== */
function resetResultScroll() {
    resultDialog.scrollTop = 0;
    dialogBody.scrollTop = 0;
}

function openResultDialog() {
    if (!resultDialog.open) resultDialog.showModal();
    resetResultScroll();
}

function showResult(data) {
    dialogBody.replaceChildren(renderResult(data));
    openResultDialog();
}

function toggleRecentResult() {
    recentResultBox.hidden = !lastResult;
}

seeRecentBtn.addEventListener('click', () => {
    if (lastResult) showResult(lastResult);
});

resultDialog.addEventListener('close', resetResultScroll);

/* ===================== Sign in: flip card & OTP ===================== */
function flipTo(showBack) {
    flipCard.classList.toggle('flipped', showBack);
    flipFront.inert = showBack;
    flipBack.inert = !showBack;
}

function openSignIn(after) {
    afterVerify = after;
    invokerDialog.showModal();
}

function resetOtp() {
    const input = $('.otp .otp-input');
    input.value = '';
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.focus();
}

function setOtpLocked(on, message) {
    flipBack.classList.toggle('otp-locked', on);
    OTP.querySelectorAll('input').forEach(i => i.disabled = on);
    verifyBtn.toggleAttribute('disabled', on);

    if (on) {
        otpError.textContent = message;
        OTP.classList.add('is-invalid');
    } else {
        OTP.classList.remove('is-invalid');
    }
}

const sendOTP = () => postText('send_otp.do', { signInEmail: signInEmail.value.trim() });

function setLinksEnabled(on) {
    [changeEmailBtn, resendBtn].forEach(b => b.toggleAttribute('disabled', !on));
}

function countDownStart() {
    clearInterval(countdown);
    setLinksEnabled(false);
    timerBox.classList.remove('hidden');
    let timeLeft = 60;

    const tick = () => {
        timer.textContent = '00:' + String(timeLeft).padStart(2, '0');
        if (timeLeft-- <= 0) {
            clearInterval(countdown);
            setLinksEnabled(true);
            timerBox.classList.add('hidden');
        }
    };
    tick();
    countdown = setInterval(tick, 1000);
}

signInEmail.addEventListener('input', () => {
    const value = signInEmail.value.trim();
    const ok = EMAIL_RE.test(value);
    signInEmail.classList.toggle('is-valid', ok);
    signInEmail.classList.toggle('is-invalid', !ok && value !== '');
    sendOTPBtn.toggleAttribute('disabled', !ok);
});

sendOTPBtn.addEventListener('click', async () => {
    sendOTPBtn.innerText = 'Sending OTP...';
    sendOTPBtn.setAttribute('disabled', 'true');

    let result = 'false';
    try {
        result = await sendOTP();
    } catch (err) {
        console.log(err);
    }

    if (result === 'true') {
        sendOTPBtn.innerText = 'OTP Sent Successfully';
        sendOTPBtn.classList.replace('theme-accent', 'theme-success');
        countDownStart();
        setTimeout(() => flipTo(true), 1000);
        return;
    }

    sendOTPBtn.innerText = result === 'cooldown' ? 'Please wait a minute and retry' : 'Could not send OTP';
    setTimeout(() => {
        sendOTPBtn.innerText = 'Send OTP';
        sendOTPBtn.removeAttribute('disabled');
    }, 3000);
});

resendBtn.addEventListener('click', async () => {
    if (await sendOTP().catch(() => 'false') === 'true') {
        setOtpLocked(false);
        resetOtp();
        countDownStart();
    }
});

changeEmailBtn.addEventListener('click', () => {
    flipTo(false);
    setOtpLocked(false);
    OTP.classList.remove('is-invalid');
    sendOTPBtn.setAttribute('disabled', 'true');
    sendOTPBtn.innerText = 'Send OTP';
    sendOTPBtn.classList.replace('theme-success', 'theme-accent');
});

OTP.addEventListener('input', () => OTP.classList.remove('is-invalid'));

invokerDialog.addEventListener('close', () => {
    clearInterval(countdown);
    setLinksEnabled(true);
    timerBox.classList.remove('hidden');
    timer.textContent = '01:00';

    signInEmail.value = '';
    signInEmail.classList.remove('is-valid', 'is-invalid');
    setOtpLocked(false);
    resetOtp();
    OTP.classList.remove('is-invalid');

    sendOTPBtn.setAttribute('disabled', 'true');
    sendOTPBtn.innerText = 'Send OTP';
    sendOTPBtn.classList.replace('theme-success', 'theme-accent');

    verifyBtn.innerText = 'Verify';
    verifyBtn.classList.replace('theme-success', 'theme-accent');
    verifyBtn.removeAttribute('disabled');

    flipTo(false);
});

/* ===================== Sign in: verify, sign in/out buttons ===================== */
function setSignedIn(on) {
    signinBtn.hidden = on;
    signoutBtn.hidden = !on;
}

verifyBtn.addEventListener('click', async () => {
    const code = [...OTP.querySelectorAll('input')].map(i => i.value).join('').trim();
    if (code.length !== 6) {
        otpError.textContent = OTP_MESSAGES.false;
        OTP.classList.add('is-invalid');
        return;
    }

    verifyBtn.setAttribute('disabled', 'true');
    try {
        const address = signInEmail.value.trim().toLowerCase();
        const result = await postText('verify_otp.do', { signInEmail: address, otp: code });

        if (result !== 'true') {
            if (result === 'locked' || result === 'expired') {
                setOtpLocked(true, OTP_MESSAGES[result]);
            } else {
                otpError.textContent = OTP_MESSAGES.false;
                OTP.classList.add('is-invalid');
            }
            return;
        }

        historyVerified = true;
        lockEmail(address);
        setSignedIn(true);

        if (afterVerify === 'history') {
            const resp = await fetch('history.do', { method: 'POST' });
            if (!resp.ok) throw new Error('Server returned ' + resp.status);
            showHistory(await resp.json());
        } else {
            invokerDialog.close();
        }
    } catch (err) {
        console.log(err);
    } finally {
        verifyBtn.toggleAttribute('disabled', flipBack.classList.contains('otp-locked'));
    }
});

signinBtn.addEventListener('click', () => openSignIn('none'));

signoutBtn.addEventListener('click', async () => {
    await fetch('signout.do', { method: 'POST' }).catch(() => { });
    location.reload();
});

/* ===================== History ===================== */
function historyColors(score) {
    const [background, border, color] = SCORE_COLORS[scoreLevel(score)];
    return { background, border: `1px solid ${border}`, borderLeft: `6px solid ${border}`, color };
}

function showHistory(items) {
    if (!invokerDrawer.open) invokerDrawer.showModal();
    if (invokerDialog.open) invokerDialog.close();

    historyList.replaceChildren();
    noResult.hidden = items.length > 0;

    items.forEach(h => {
        const score = clampScore(h.score);

        const btn = make('button', 'history-item');
        btn.type = 'button';
        Object.assign(btn.style, historyColors(score));

        const left = make('span');
        left.append(make('strong', '', h.job_title || '-'), make('br'),
            make('small', '', h.company_name || ''));

        const right = make('span');
        const when = h.parsed_at ? new Date(h.parsed_at).toLocaleString() : '';
        right.append(make('strong', '', score + '%'), make('br'), make('small', '', when));

        btn.append(left, right);
        btn.addEventListener('click', () =>
            showResult({ ...h.result, company_name: h.company_name, job_title: h.job_title }));
        historyList.append(btn);
    });
}

historyBtn.addEventListener('click', async () => {
    if (!historyVerified) {
        openSignIn('history');
        return;
    }

    historyList.replaceChildren(make('p', 'hint-text', 'Loading...'));
    noResult.hidden = true;
    if (!invokerDrawer.open) invokerDrawer.showModal();

    try {
        const resp = await fetch('history.do', { method: 'POST' });
        if (!resp.ok) throw new Error('Server returned ' + resp.status);
        showHistory(await resp.json());
    } catch (err) {
        historyVerified = false;
        invokerDrawer.close();
        openSignIn('history');
    }
});

/* ===================== Init ===================== */
if (emailLocked) {
    valid.email = true;
    email.classList.add('is-valid');
}
toggleRecentResult();
flipTo(false);