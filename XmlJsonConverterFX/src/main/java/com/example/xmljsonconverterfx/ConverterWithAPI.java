package com.example.xmljsonconverterfx;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class ConverterWithAPI {

    private final String apiBaseUrl;

    public ConverterWithAPI(String apiBaseUrl) {
        this.apiBaseUrl = apiBaseUrl;
    }

   
    public String xmlToJson(String xmlContent) throws IOException {
        return sendRequest("/xmltojson", "application/xml", xmlContent);
    }

    public String jsonToXml(String jsonContent) throws IOException {
        return sendRequest("/jsontoxml", "application/json", jsonContent);
    }

  
    private String sendRequest(String endpoint, String contentType, String body) throws IOException {
        URL url = new URL(apiBaseUrl + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", contentType);
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes());
        }

        InputStream is = (conn.getResponseCode() < 400)
                ? conn.getInputStream()
                : conn.getErrorStream();

        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line).append("\n");
        }

        return response.toString();
    }
}
