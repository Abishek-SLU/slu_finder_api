package com.app.service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Service
public class GmailApiService {

    @Value("${gmail.client.id:}")
    private String clientId;

    @Value("${gmail.client.secret:}")
    private String clientSecret;

    @Value("${gmail.refresh.token:}")
    private String refreshToken;

    @Value("${gmail.sender.email:}")
    private String senderEmail;

    private final RestTemplate restTemplate =
            new RestTemplateBuilder()
                    .setConnectTimeout(Duration.ofSeconds(10))
                    .setReadTimeout(Duration.ofSeconds(15))
                    .build();

    private String getAccessToken() {

        String url = "https://oauth2.googleapis.com/token";

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();

        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("refresh_token", refreshToken);
        body.add("grant_type", "refresh_token");

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        Map<?, ?> response = restTemplate.postForObject(
                url, request, Map.class);

        if (response == null ||
                response.get("access_token") == null) {

            throw new IllegalStateException(
                    "Gmail access token unavailable");
        }

        return response.get("access_token").toString();
    }

    public void sendEmail(
            String to,
            String subject,
            String text) {

        try {

            if (clientId.isEmpty() ||
                    clientSecret.isEmpty() ||
                    refreshToken.isEmpty() ||
                    senderEmail.isEmpty()) {

                throw new IllegalStateException(
                        "Gmail API configuration is incomplete");
            }

            String accessToken = getAccessToken();

            Session session = Session.getInstance(
                    new Properties());

            MimeMessage message =
                    new MimeMessage(session);

            message.setFrom(
                    new InternetAddress(senderEmail));

            message.addRecipient(
                    Message.RecipientType.TO,
                    new InternetAddress(to));

            message.setSubject(subject, "UTF-8");

            message.setText(text, "UTF-8");

            ByteArrayOutputStream buffer =
                    new ByteArrayOutputStream();

            message.writeTo(buffer);

            String encodedMessage =
                    Base64.getUrlEncoder()
                            .withoutPadding()
                            .encodeToString(
                                    buffer.toByteArray());

            Map<String, String> body = new HashMap<>();

            body.put("raw", encodedMessage);

            HttpHeaders headers = new HttpHeaders();

            headers.setContentType(
                    MediaType.APPLICATION_JSON);

            headers.setBearerAuth(accessToken);

            HttpEntity<Map<String, String>> request =
                    new HttpEntity<>(body, headers);

            restTemplate.postForEntity(
                    "https://gmail.googleapis.com/gmail/v1/users/me/messages/send",
                    request,
                    String.class);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to send verification email. "
                    + "Please try again later.");
        }
    }
}