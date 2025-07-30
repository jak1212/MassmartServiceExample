package MassmartWebServiceApp.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@Service
public class CaptchaService {



    private static final Logger logger = LoggerFactory.getLogger(CaptchaService.class);

    @Value("${recaptcha.secret}")
    private String recaptchaSecret;

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    public boolean verify(String token) {
        if (token == null || token.isBlank()) {
            logger.warn("Missing reCAPTCHA token");
            return false;
        }

        RestTemplate restTemplate = new RestTemplate();
        try {
            Map<String, String> body = new HashMap<>();
            body.put("secret", recaptchaSecret);
            body.put("response", token);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    VERIFY_URL + "?secret={secret}&response={response}",
                    null,
                    Map.class,
                    body
            );

            Map<String, Object> responseBody = response.getBody();

            if (responseBody == null) {
                logger.error("Empty response from reCAPTCHA API");
                return false;
            }

            Boolean success = (Boolean) responseBody.get("success");
            if (Boolean.TRUE.equals(success)) {
                logger.info("reCAPTCHA validation passed");
                return true;
            } else {
                logger.warn("reCAPTCHA validation failed: {}", responseBody);
                return false;
            }
        } catch (RestClientException e) {
            logger.error("Error verifying reCAPTCHA: {}", e.getMessage());
            return false;
        }
    }
}
