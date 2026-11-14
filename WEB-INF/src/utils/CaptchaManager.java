package utils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;

public class CaptchaManager {
    private static String secretKey;

    private static String url = "https://www.google.com/recaptcha/api/siteverify";

    public static boolean checkReCaptchaResponse(String reCaptchaResponse) {

        String reqURL = url + "?secret=" + secretKey + "&response=" + reCaptchaResponse;

        boolean flag = false;

        try {
            URL url = new URL(reqURL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            connection.connect();

            DataOutputStream dos = new DataOutputStream(connection.getOutputStream());

            dos.flush();
            dos.close();

            int statusCode = connection.getResponseCode();

            if (statusCode == HttpURLConnection.HTTP_OK) {
                InputStream is = connection.getInputStream();

                JsonReader jr = Json.createReader(is);

                JsonObject jo = jr.readObject();

                flag = jo.getBoolean("success");
            }
        } catch (MalformedURLException | ProtocolException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return flag;
    }

    public static void setSecretKey(String secretKey) {
        CaptchaManager.secretKey = secretKey;
    }
}
