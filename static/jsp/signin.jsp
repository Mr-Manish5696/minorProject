<dialog class="dialog" id="invokerDialog" aria-labelledby="invokerDialogLabel">
    <div class="dialog-header">
        <h1 class="dialog-title fg-accent" id="invokerDialogLabel">Sign In</h1>
        <button type="button" class="btn-close" commandfor="invokerDialog" command="close" aria-label="Close"></button>
    </div>
    <div class="dialog-body">
        <div class="flip-card mx-auto w-100">
            <div class="flip-inner">
                <!-- Front: email -->
                <div class="flip-face flip-front card theme-accent shadow">
                    <div class="card-body rounded shadow">
                        <p class="mb-5 fg-accent">Sign in to save your analysed resumes and view them anytime. Enter
                            your email below and we'll
                            send a
                            6-digit code to confirm it's you.</p>
                        <div class="form-floating">
                            <label for="signin-email" class="fg-accent">Email address</label>
                            <input type="email" class="form-control signin-email" id="signin-email" name="signinEmail"
                                placeholder="name@example.com" required>
                            <p class="invalid-feedback my-0">Please enter a valid email address.</p>
                            <p class="invalid-feedback wrong-email my-0">Wrong email or no analysed result were saved
                                with
                                this email.
                            </p>
                        </div>
                        <button type="button" class="sent-otp-btn btn-solid theme-accent mx-auto d-block px-8 mt-8"
                            disabled>Send OTP</button>
                    </div>
                </div>

                <!-- Back: OTP -->
                <div class="flip-face flip-back card theme-accent shadow">
                    <div class="card-body rounded shadow">
                        <div class="mt-10 mb-2">
                            <div class="otp d-flex justify-content-center" data-bs-otp>
                                <input type="text" class="otp-input" maxlength="6" inputmode="numeric"
                                    autocomplete="one-time-code" aria-label="Verification code">
                            </div>
                            <p class="invalid-feedback otp-error text-center">Wrong or expired code.</p>
                        </div>
                        <div class="d-flex justify-content-center gap-10">
                            <div class="align-self-center hint-text">
                                Didn't get the code?<button type="button" id="resend-otp-btn"
                                    class="resend-btn">Resend</button>
                            </div>
                            <div class="timer-box align-self-center hint-text">
                                Remaining time: <span class="timer">01:00</span>
                            </div>
                        </div>
                        <button type="button" id="verify-otp-btn"
                            class="btn-solid theme-accent mx-auto d-block col-4 mt-8 mb-2">Verify</button>
                        <div class="text-center hint-text">Wrong email?<button type="button"
                                class="change-email-btn">change</button></div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</dialog>