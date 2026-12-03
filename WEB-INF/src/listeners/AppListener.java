package listeners;

import java.util.logging.Logger;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import utils.AnalyseResumeAIManager;
import utils.CaptchaManager;
import utils.DBManager;
import utils.EmailManager;

@WebListener
public class AppListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AppListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent ev) {
        ServletContext ctx = ev.getServletContext();

        LOG.info("Resume Analyser starting");

        DBManager.configure(
                ctx.getInitParameter("dbprotocol"),
                ctx.getInitParameter("dbdriver"),
                ctx.getInitParameter("dbhost"),
                ctx.getInitParameter("dbport"),
                ctx.getInitParameter("dbname"),
                ctx.getInitParameter("dbuser"),
                ctx.getInitParameter("dbpassword"));

        EmailManager.configure(
                ctx.getInitParameter("app_email"),
                ctx.getInitParameter("app_email_password"),
                ctx.getInitParameter("smtp_host"),
                ctx.getInitParameter("smtp_port"));

        CaptchaManager.configure(
                ctx.getInitParameter("captcha_site_key"),
                ctx.getInitParameter("captcha_api_key"),
                ctx.getInitParameter("captcha_project_id"),
                ctx.getInitParameter("captcha_hostname"));

        AnalyseResumeAIManager.configure(ctx.getInitParameter("analyser_api_key"));

        LOG.info("Resume Analyser started");
    }

    @Override
    public void contextDestroyed(ServletContextEvent ev) {
        // Servlet 3.x ke liye ye method zaroori hai
    }
}
