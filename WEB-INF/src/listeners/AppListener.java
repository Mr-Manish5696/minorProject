package listeners;

import java.util.logging.Logger;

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

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            LOG.severe("Environment variable missing: " + name);
            return null;
        }
        return value;
    }

    @Override
    public void contextInitialized(ServletContextEvent ev) {
        LOG.info("Resume Analyser starting");

        try {
            DBManager.configure(
                    env("dbprotocol"),
                    env("dbdriver"),
                    env("dbhost"),
                    env("dbport"),
                    env("dbname"),
                    env("dbuser"),
                    env("dbpassword"));

            EmailManager.configure(
                    env("app_email"),
                    env("app_email_password"),
                    env("smtp_host"),
                    env("smtp_port"));

            CaptchaManager.configure(
                    env("captcha_site_key"),
                    env("captcha_api_key"),
                    env("captcha_project_id"),
                    env("captcha_hostname"));

            AnalyseResumeAIManager.configure(env("analyser_api_key"));

            LOG.info("Resume Analyser started");
        } catch (Throwable t) {
            LOG.log(java.util.logging.Level.SEVERE, "Startup config failed", t);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent ev) {
    }
}