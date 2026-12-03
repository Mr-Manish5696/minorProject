package utils;

public class EmailTemplate {

    static final String BRAND = "Automate Resume Analyser";
    private static final String COLOR = "#6d3cf5";
    private static final int OTP_VALID_MINUTES = 10;

    private static final String TEMPLATE = "<!DOCTYPE html>"
            + "<html lang='en'><head>"
            + "<meta charset='UTF-8'>"
            + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
            + "</head>"
            + "<body style='margin:0;padding:0;background-color:#f3f1fb;'>"

            // preheader: inbox
            + "<div style='display:none;max-height:0;overflow:hidden;opacity:0;color:#f3f1fb;'>"
            + "Your verification code is {{OTP}}. It is valid for {{MINUTES}} minutes.</div>"

            + "<table role='presentation' width='100%' cellspacing='0' cellpadding='0' border='0' "
            + "style='background-color:#f3f1fb;padding:32px 12px;'>"
            + "<tr><td align='center'>"

            + "<table role='presentation' width='600' cellspacing='0' cellpadding='0' border='0' "
            + "style='width:100%;max-width:600px;background-color:#ffffff;border-radius:12px;"
            + "overflow:hidden;font-family:Segoe UI,Helvetica,Arial,sans-serif;'>"

            // header
            + "<tr><td style='background-color:{{COLOR}};padding:28px 32px;'>"
            + "<div style='color:#ffffff;font-size:22px;font-weight:700;letter-spacing:0.3px;'>{{BRAND}}</div>"
            + "<div style='color:#e4dcff;font-size:13px;margin-top:4px;'>Email verification</div>"
            + "</td></tr>"

            // body
            + "<tr><td style='padding:32px 32px 8px 32px;color:#2b2b3a;'>"
            + "<p style='margin:0 0 14px 0;font-size:18px;font-weight:600;'>Hello,</p>"
            + "<p style='margin:0 0 22px 0;font-size:15px;line-height:1.6;color:#4a4a5a;'>"
            + "Use the code below to verify your mail and view the results of your previously analysed resumes.</p>"
            + "</td></tr>"

            // OTP box
            + "<tr><td align='center' style='padding:0 32px 8px 32px;'>"
            + "<div style='background-color:#f5f2ff;border:1px dashed {{COLOR}};border-radius:10px;padding:20px 12px;'>"
            + "<div style='font-size:12px;color:#7a7a8c;letter-spacing:1px;text-transform:uppercase;"
            + "margin-bottom:8px;'>Your verification code</div>"
            + "<div style='font-family:Consolas,Menlo,Courier New,monospace;font-size:36px;font-weight:700;"
            + "letter-spacing:10px;color:{{COLOR}};'>{{OTP}}</div>"
            + "</div></td></tr>"

            // expiry + security note
            + "<tr><td style='padding:20px 32px 8px 32px;'>"
            + "<p style='margin:0 0 12px 0;font-size:14px;line-height:1.6;color:#4a4a5a;'>"
            + "This code is valid for <b>{{MINUTES}} minutes</b> and can be used only once.</p>"
            + "<p style='margin:0;font-size:13px;line-height:1.6;color:#7a7a8c;'>"
            + "For your security, never share this code with anyone. "
            + "If you did not request it, you can safely ignore this email.</p>"
            + "</td></tr>"

            // signature
            + "<tr><td style='padding:24px 32px 32px 32px;'>"
            + "<p style='margin:0;font-size:14px;color:#4a4a5a;'>Regards,</p>"
            + "<p style='margin:4px 0 0 0;font-size:14px;font-weight:700;color:#2b2b3a;'>{{BRAND}} Team</p>"
            + "</td></tr>"

            // footer
            + "<tr><td style='background-color:#faf9fd;border-top:1px solid #ece8f7;padding:18px 32px;"
            + "text-align:center;'>"
            + "<p style='margin:0;font-size:12px;color:#9a9aab;line-height:1.6;'>"
            + "This is an automated message, please do not reply.<br>"
            + "{{BRAND}} &middot; Jabalpur, India</p>"
            + "</td></tr>"

            + "</table></td></tr></table></body></html>";

    private EmailTemplate() {
    }

    public static String getVerificationMail(String otp) {
        return TEMPLATE
                .replace("{{BRAND}}", BRAND)
                .replace("{{COLOR}}", COLOR)
                .replace("{{MINUTES}}", String.valueOf(OTP_VALID_MINUTES))
                .replace("{{OTP}}", otp);
    }
}
