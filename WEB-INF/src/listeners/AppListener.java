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
                ctx.getInitParameter(System.getenv("dbprotocol")),
                ctx.getInitParameter(System.getenv("dbdriver")),
                ctx.getInitParameter(System.getenv("dbhost")),
                ctx.getInitParameter(System.getenv("dbport")),
                ctx.getInitParameter(System.getenv("dbname")),
                ctx.getInitParameter(System.getenv("dbuser")),
                ctx.getInitParameter(System.getenv("dbpassword")));

        EmailManager.configure(
                ctx.getInitParameter(System.getenv("app_email")),
                ctx.getInitParameter(System.getenv("app_email_password")),
                ctx.getInitParameter(System.getenv("smtp_host")),
                ctx.getInitParameter(System.getenv("smtp_port")));

        CaptchaManager.configure(
                ctx.getInitParameter(System.getenv("captcha_site_key")),
                ctx.getInitParameter(System.getenv("captcha_api_key")),
                ctx.getInitParameter(System.getenv("captcha_project_id")),
                ctx.getInitParameter(System.getenv("captcha_hostname")));

        AnalyseResumeAIManager.configure(ctx.getInitParameter(System.getenv("analyser_api_key")));

        LOG.info("Resume Analyser started");
    }

    @Override
    public void contextDestroyed(ServletContextEvent ev) {
        // Servlet 3.x ke liye ye method zaroori hai
    }
}
