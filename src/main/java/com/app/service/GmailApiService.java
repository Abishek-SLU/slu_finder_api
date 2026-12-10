
package com.app.service;

import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GmailApiService {

    private static final Logger logger =
            LoggerFactory.getLogger(GmailApiService.class);

    @Value("${gmail.client.id:}")
    private String clientId;

    @Value("${gmail.client.secret:}")
    private String clientSecret;

    @Value("${gmail.refresh.token:}")
    private String refreshToken;

    @Value("${gmail.sender.email:}")
    private String senderEmail;

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    private final RestTemplate restTemplate =
            new RestTemplateBuilder()
                    .setConnectTimeout(Duration.ofSeconds(10))
                    .setReadTimeout(Duration.ofSeconds(15))
                    .build();

    private String getAccessToken() {

        String url =
                "https://oauth2.googleapis.com/token";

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
                url,
                request,
                Map.class);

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

        String stage = "CONFIGURATION";

        try {

            // Check Gmail configuration

            if (clientId.trim().isEmpty() ||
                    clientSecret.trim().isEmpty() ||
                    refreshToken.trim().isEmpty() ||
                    senderEmail.trim().isEmpty()) {

                logger.error(
                        "Gmail configuration missing: "
                        + "clientId={}, clientSecret={}, "
                        + "refreshToken={}, senderEmail={}",
                        clientId.trim().isEmpty(),
                        clientSecret.trim().isEmpty(),
                        refreshToken.trim().isEmpty(),
                        senderEmail.trim().isEmpty());

                throw new IllegalStateException(
                        "Gmail API configuration is incomplete");
            }

            logger.info(
                    "Gmail API configuration validated");

            // Generate OAuth access token

            stage = "OAUTH_TOKEN";

            logger.info(
                    "Requesting Gmail OAuth access token");

            String accessToken = getAccessToken();

            logger.info(
                    "Gmail OAuth access token received");

            // Create MIME email message

            stage = "MESSAGE_CREATION";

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

            message.saveChanges();

            // Convert message to Base64URL

            ByteArrayOutputStream buffer =
                    new ByteArrayOutputStream();

            message.writeTo(buffer);

            String encodedMessage =
                    Base64.getUrlEncoder()
                            .withoutPadding()
                            .encodeToString(
                                    buffer.toByteArray());

            Map<String, String> body =
                    new HashMap<>();

            body.put("raw", encodedMessage);

            // Prepare Gmail API request

            HttpHeaders headers =
                    new HttpHeaders();

            headers.setContentType(
                    MediaType.APPLICATION_JSON);

            headers.setBearerAuth(accessToken);

            HttpEntity<Map<String, String>> request =
                    new HttpEntity<>(body, headers);

            // Send email through Gmail REST API

            stage = "GMAIL_SEND";

            logger.info(
                    "Sending email through Gmail REST API");

            restTemplate.postForEntity(
                    "https://gmail.googleapis.com"
                    + "/gmail/v1/users/me/messages/send",
                    request,
                    String.class);

            logger.info(
                    "Gmail API accepted email successfully");

        } catch (HttpStatusCodeException e) {

            String errorCode = "unknown";

            try {

                JsonNode root = objectMapper.readTree(
                        e.getResponseBodyAsString());

                JsonNode error = root.path("error");

                if (error.isTextual()) {

                    errorCode = error.asText();

                } else {

                    errorCode = error.path("status")
                            .asText("unknown");
                }

                errorCode = errorCode.replaceAll(
                        "[^a-zA-Z0-9_-]", "");

            } catch (Exception ignored) {

                // Do not log sensitive response bodies.
            }

            logger.error(
                    "Gmail API failed. Stage: {}, "
                    + "HTTP status: {}, Error code: {}",
                    stage,
                    e.getStatusCode().value(),
                    errorCode);

            throw new IllegalStateException(
                    "Unable to send verification email. "
                    + "Please try again later.");

        } catch (ResourceAccessException e) {

            Throwable cause =
                    e.getMostSpecificCause();

            logger.error(
                    "Gmail API network failure. "
                    + "Stage: {}, Cause: {}",
                    stage,
                    cause.getClass().getSimpleName());

            throw new IllegalStateException(
                    "Unable to send verification email. "
                    + "Please try again later.");

        } catch (Exception e) {

            logger.error(
                    "Gmail email service failed. "
                    + "Stage: {}, Exception: {}",
                    stage,
                    e.getClass().getSimpleName());

            throw new IllegalStateException(
                    "Unable to send verification email. "
                    + "Please try again later.");
        }
    }
}
