<dialog class="dialog dialog-slide-down dialog-scrollable dialog-lg bg-accent" id="contact-dialog"
    aria-labelledby="contactDialogLabel">
    <div class="dialog-header fg-white">
        <h1 class="dialog-title" id="contactDialogLabel">Contact us</h1>
        <button type="button" class="btn-close" data-bs-dismiss="dialog" aria-label="Close"></button>
    </div>

    <!-- about-body se colors aur headings ka style milta hai (about.css), contact-body se cards (contact.css) -->
    <div class="dialog-body about-body contact-body rounded-bottom-6 p-9">
        <!-- Heading -->
        <div class="text-center mb-5">
            <h2 class="fw-bold">Get In Touch</h2>
            <p class="text-secondary">
                Have questions or suggestions? We'd love to hear from you.
            </p>
        </div>

        <div class="row g-4">

            <!-- Contact Information -->
            <div class="col-lg-5">

                <div class="contact-card">

                    <h4 class="fw-bold mb-4">Contact Information</h4>

                    <!-- Location -->
                    <div class="d-flex gap-3 mb-4">
                        <div>
                            <h6 class="fw-bold mb-1">Our Location</h6>
                            <p class="text-secondary mb-0">
                                Jabalpur, Madhya Pradesh, India
                            </p>
                        </div>
                    </div>

                    <!-- Website -->
                    <div class="d-flex gap-3 mb-4">
                        <div>
                            <h6 class="fw-bold mb-1">Website</h6>
                            <a href="index.jsp" class="text-secondary text-decoration-none">
                                Automated Resume Analyser
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Contact Form -->
            <div class="col-lg-7">

                <div class="contact-card">

                    <h4 class="fw-bold mb-4">Send Us A Message</h4>

                    <form class="contact-request" action="contact.do" method="post">
                        <div class="mb-3">
                            <label class="form-label">Your Name</label>
                            <input type="text" name="name" class="form-control" placeholder="Enter your name" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Email Address</label>
                            <input type="email" name="email" class="form-control" placeholder="Enter your email"
                                required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Subject</label>
                            <input type="text" name="subject" class="form-control" placeholder="Enter subject" required>
                        </div>

                        <div class="mb-4">
                            <label class="form-label">Your Message</label>
                            <textarea name="message" class="form-control" rows="5"
                                placeholder="Write your message here..." required></textarea>
                        </div>

                        <button type="submit" class="btn btn-contact">
                            Send Message <i class="bi bi-send ms-2"></i>
                        </button>

                    </form>

                </div>
            </div>
        </div>
    </div>
    <div class="toast" id="contactToast" role="status" aria-atomic="true"
        style="position: fixed; right: 1rem; bottom: 1rem; z-index: 9999;">
        <div class="toast-header">
            <strong class="me-auto">Contact us</strong>
            <button type="button" class="btn-close" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
        <div class="toast-body" id="contactToastBody"></div>
    </div>
</dialog>