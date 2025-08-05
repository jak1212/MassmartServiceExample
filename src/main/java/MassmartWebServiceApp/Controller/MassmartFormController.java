package MassmartWebServiceApp.Controller;


import MassmartWebServiceApp.Resources.MassmartIncident;
import MassmartWebServiceApp.Services.CaptchaService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MassmartFormController {

    @Autowired
    private CaptchaService recaptchaService;

    @Value("${recaptcha.site.key}")
    private String recaptchaSiteKey;

    private static final Logger logger = LoggerFactory.getLogger(MassmartFormController.class);

    @PostMapping("/submitIncident")
    public String submitIncident(@RequestParam("g-recaptcha-response") String captchaResponse,
                                 @RequestParam("reporterName") String reporterName,
                                 @RequestParam("reporterEmail") String reporterEmail,
                                 Model model) {


        if (!recaptchaService.verify(captchaResponse)) {
            model.addAttribute("siteKey", recaptchaSiteKey);
            model.addAttribute("errorMessage", "Captcha failed or verification error. Please try again.");
            logger.warn("Captcha failed");
            return "MassmartFormPOC";
        }
        // Build JSON payload for OneTrust
        Map<String, Object> payload = new HashMap<>();
        payload.put("orgGroupId", "3593dc91-8f35-4190-a986-4fb7a083bb5a");

        Map<String, Object> attributeValues = new HashMap<>();
        attributeValues.put("attributeTextValue.value2",
                List.of(Map.of("value", reporterEmail)));
        attributeValues.put("attributeTextValue.value7",
                List.of(Map.of("value", reporterName)));

        payload.put("attributeValues", attributeValues);

        // Call OneTrust API
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth("eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCIsImtpZCI6Imp3dCJ9.eyJyb2xlIjoiQXBpIEtleSBVc2VyIiwidXNlcl9uYW1lIjoiNTEwOWUxYzFkNWI5NDY3M2FhM2U5M2M5NDQyYTM1ZGZAYXBpLm9uZXRydXN0LmNvbSIsImxhbmd1YWdlSWQiOjEsInNlc3Npb25JZCI6IjlmNmQ1Njg4LTY5ZTQtNDU2My1iMjU4LWRiM2ZmYTBmMTdkMiIsInRlbmFudEd1aWQiOiI1MTA5ZTFjMS1kNWI5LTQ2NzMtYWEzZS05M2M5NDQyYTM1ZGYiLCJjbGllbnRfaWQiOiI4MWUxMzAzZWZiMGU0MjU2YjBmNjdlN2FmM2RhNWY5MiIsIm9yZ0dyb3VwSWQiOiIzNTkzZGM5MS04ZjM1LTQxOTAtYTk4Ni00ZmI3YTA4M2JiNWEiLCJvcmdHcm91cEd1aWQiOiIzNTkzZGM5MS04ZjM1LTQxOTAtYTk4Ni00ZmI3YTA4M2JiNWEiLCJvdC1zY29wZXMiOiJJTkNJREVOVCxJTkNJREVOVF9DUkVBVEUsSU5DSURFTlRfUkVBRCIsInNjb3BlIjpbXSwidGVuYW50SWQiOjQsImd1aWQiOiIwNDYwZjc0Ny0xYjgzLTRkZmEtOTY4MS0zZDZmMzUwYTQ0MWYiLCJleHAiOjE3ODUzNTE4MzQsImV4cGlyZXNfaW4iOjMxNTM2MDAwLCJqdGkiOiI0VUVvYXFqNDE0M25TdXdVSmlaM2FqMHhEdE0iLCJlbWFpbCI6IjUxMDllMWMxZDViOTQ2NzNhYTNlOTNjOTQ0MmEzNWRmQGFwaS5vbmV0cnVzdC5jb20ifQ.VkHRf1WAzP0w4x82N_3tGuIOmar9WSLe6YZj9yk-qUjzPbxf3PKJZoykbFVCclzJqelOku0AivaH35rPwXybxgY8cgqq4Sx15hCpAxlElC2fnUXwOhKvvDeqMAMAg98D-c8Vem9cOvOKCLpZnNb1K_ZisGIuAXw4qM_fsJ9Q-yTDOPU3L1dcTSjUSP0tFpEoCk1n6b1SJTczPWTSpcOyuOGqqljQ3Cjnkc8PE3vnRSR57Hd6J1wRiaD7_JIQV-_KI5p-reKpxRum9gibzKfyiIhb2laYriBBpa8tBgxTLEC-yQcgMoNrEsYG8EJfI8yRzTTqzeQMM5sXRBA6Iq6sHg");
        HttpEntity<Map<String, Object>> newIncidentRequest = new HttpEntity<>(payload, headers);

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.postForEntity(
                "https://walmart-uat.my.onetrust.com/api/incident/v1/incidents", newIncidentRequest, String.class);


        if (!response.getStatusCode().is2xxSuccessful()) {
            model.addAttribute("errorMessage", "Failed to submit incident to OneTrust.");
            logger.error("Failed to register incident reported by " + reporterName + " " + reporterEmail + " " + response.getStatusCode() + " " +response.getBody());
            return "redirect:/incidentForm";
        }


logger.info("Incident created" + " " + response.getBody());
        return "ThankYou";
    }

    @GetMapping("/incidentform")
    public String getIncidentForm(Model model, @ModelAttribute("errorMessage") String errorMessage) {
        model.addAttribute("siteKey", recaptchaSiteKey);
        return "MassmartFormPOC";
    }
}
