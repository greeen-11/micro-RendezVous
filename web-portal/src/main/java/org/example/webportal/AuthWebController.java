package org.example.webportal;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.RestTemplate;

@Controller
@RequiredArgsConstructor
public class AuthWebController {

    private final RestTemplate restTemplate;

    @Value("${auth.base-url}")
    private String authBaseUrl;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login"; // templates/login.html
    }

    @PostMapping("/login")
    public String doLogin(@ModelAttribute("loginRequest") LoginRequest loginRequest,
                          HttpSession session,
                          HttpServletRequest request,
                          Model model) {
        try {
            String url = authBaseUrl + "/auth/login";
            AuthResponse authResponse = restTemplate.postForObject(url, loginRequest, AuthResponse.class);

            if (authResponse == null || authResponse.getToken() == null) {
                model.addAttribute("error", "Identifiants invalides");
                return "login";
            }

            session.setAttribute("JWT_TOKEN", authResponse.getToken());
            session.setAttribute("CURRENT_USER_ID", authResponse.getUserId());
            session.setAttribute("CURRENT_USERNAME", authResponse.getUsername());

            return "redirect:" + buildRedirectUrl(request, "/services");
        } catch (Exception e) {
            model.addAttribute("error", "Identifiants invalides");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private String buildRedirectUrl(HttpServletRequest request, String path) {
        String forwardedHost = request.getHeader("X-Forwarded-Host");
        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        String forwardedPort = request.getHeader("X-Forwarded-Port");

        if (forwardedHost != null && !forwardedHost.isBlank()) {
            String proto = (forwardedProto != null && !forwardedProto.isBlank())
                    ? forwardedProto
                    : request.getScheme();
            
            // Add port if X-Forwarded-Port is set and differs from default
            String host = forwardedHost;
            if (forwardedPort != null && !forwardedPort.isBlank()) {
                int port = Integer.parseInt(forwardedPort);
                boolean isDefaultPort = (proto.equals("https") && port == 443) || 
                                       (proto.equals("http") && port == 80);
                if (!isDefaultPort) {
                    host = forwardedHost + ":" + forwardedPort;
                }
            }
            
            String normalizedPath = path.startsWith("/") ? path : "/" + path;
            return proto + "://" + host + normalizedPath;
        }

        return path.startsWith("/") ? path : "/" + path;
    }
}
