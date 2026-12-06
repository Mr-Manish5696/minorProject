package utils;

import java.io.UnsupportedEncodingException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailManager {

    private static final Logger LOG = Logger.getLogger(EmailManager.class.getName());

    private static Session session;
    private static String fromEmail;

    private EmailManager() {
    }

    public static void configure(String email, String password, String host, String port) {
        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

        fromEmail = email;
        session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(email, password);
            }
        });
    }

    /** toEmail pehle se validate hona chahiye (Validator.isValidEmail). */
    public static boolean sendEmail(String toEmail, String otp) {
        try {
            MimeMessage mm = new MimeMessage(session);
            mm.setFrom(new InternetAddress(fromEmail, EmailTemplate.BRAND));
            mm.setRecipient(Message.RecipientType.TO, new InternetAddress(toEmail.trim()));
            mm.setSubject(otp + " is your " + EmailTemplate.BRAND + " verification code", "UTF-8");
            mm.setContent(EmailTemplate.getVerificationMail(otp), "text/html; charset=UTF-8");

            long start = System.currentTimeMillis();
            Transport.send(mm);
            LOG.info("SMTP send took " + (System.currentTimeMillis() - start) + " ms");
            System.out.println(">>>>>>>>>>>>> pass <<<<<<<<<<<<<<");
            return true;
        } catch (MessagingException | UnsupportedEncodingException e) {
            LOG.log(Level.SEVERE, "Failed to send verification email", e);
            System.out.println(">>>>>>>>>>>>> fail <<<<<<<<<<<<<<");
            return false;
        }
    }
}
