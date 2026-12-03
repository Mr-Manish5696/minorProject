package models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import utils.DBManager;
import utils.Validator;

public class Resume {

    private static final Logger LOG = Logger.getLogger(Resume.class.getName());

    private int resumeId;
    private String email;
    private String companyName;
    private String jobTitle;
    private int score;
    private String resultJson;
    private String filePath;
    private LocalDateTime parsedAt;

    /* Check Email Exist */public static boolean checkEmailExists(String email) {
        String sql = "SELECT 1 FROM resumes WHERE email = ? LIMIT 1";

        try (Connection con = DBManager.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Validator.normalizeEmail(email));
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("pass");
                return rs.next();
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to check email", e);
            return false;
        }
    }

    /* Save Analysed Resume */public boolean saveResumeData() {
        String sql = "INSERT INTO resumes "
                + "(email, company_name, job_title, score, result_json, file_path, parsed_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBManager.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Validator.normalizeEmail(email));
            ps.setString(2, companyName);
            ps.setString(3, jobTitle);
            ps.setInt(4, Math.min(100, Math.max(0, score)));
            ps.setString(5, resultJson);
            ps.setString(6, filePath);
            ps.setObject(7, parsedAt != null ? parsedAt : LocalDateTime.now(ZoneOffset.UTC));
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to save resume", e);
            return false;
        }
    }

    /* Fetch Analysed Resume */public static List<Resume> fetchByEmail(String email) {
        List<Resume> list = new ArrayList<>();
        String sql = "SELECT resume_id, email, company_name, job_title, score, result_json, file_path, parsed_at "
                + "FROM resumes WHERE email = ? ORDER BY parsed_at DESC LIMIT 50";

        try (Connection con = DBManager.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Validator.normalizeEmail(email));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resume r = new Resume();
                    r.setResumeId(rs.getInt("resume_id"));
                    r.setEmail(rs.getString("email"));
                    r.setCompanyName(rs.getString("company_name"));
                    r.setJobTitle(rs.getString("job_title"));
                    r.setScore(rs.getInt("score"));
                    r.setResultJson(rs.getString("result_json"));
                    r.setFilePath(rs.getString("file_path"));
                    r.setParsedAt(rs.getObject("parsed_at", LocalDateTime.class));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to fetch resumes", e);
        }
        return list;
    }

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getResultJson() {
        return resultJson;
    }

    public void setResultJson(String resultJson) {
        this.resultJson = resultJson;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public LocalDateTime getParsedAt() {
        return parsedAt;
    }

    public void setParsedAt(LocalDateTime parsedAt) {
        this.parsedAt = parsedAt;
    }
}
