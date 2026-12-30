package com.example.backend.Service;


import com.example.backend.Entity.User;
import com.example.backend.Repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestTemplate;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.List;
import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public CustomOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        System.out.println(">>> loadUser called");
        OAuth2User oauth2User = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration()
                .getRegistrationId();

        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");

        if ("github".equals(provider)) {

            if (email == null || email.isBlank()) {

                String accessToken = userRequest.getAccessToken()
                        .getTokenValue();

                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(accessToken);
                headers.set("Accept", "application/vnd.github+json");

                HttpEntity<Void> entity = new HttpEntity<>(headers);

                List<Map<String, Object>> emails = restTemplate.exchange(
                        "https://api.github.com/user/emails",
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<List<Map<String, Object>>>() {}
                ).getBody();

                if (emails != null) {

                    for (Map<String, Object> userEmail : emails) {

                        Boolean primary = (Boolean) userEmail.get("primary");
                        Boolean verified = (Boolean) userEmail.get("verified");

                        if (Boolean.TRUE.equals(primary)
                                && Boolean.TRUE.equals(verified)) {

                            email = (String) userEmail.get("email");
                            break;
                        }
                    }
                }
            }

            if (name == null || name.isBlank()) {
                name = oauth2User.getAttribute("login");
            }
        }

        if (email == null || email.isBlank()) {
            throw new IllegalStateException(
                    "Email not available from OAuth provider"
            );
        }

        if (name == null || name.isBlank()) {
            name = email.substring(0, email.indexOf("@"));
        }
        final String finalEmail = email;
        final String finalName = name;

        System.out.println("GitHub email = " + finalEmail);

        userRepository.findByEmail(finalEmail).ifPresentOrElse(
            existing -> System.out.println("ALREADY EXISTS, id = " + existing.getId()),
            () -> {
                User user = new User();
                user.setName(finalName);
                user.setEmail(finalEmail);
                user.setPassword(null);
                User saved = userRepository.saveAndFlush(user);
                System.out.println("SAVED, id = " + saved.getId());
            }
        );

        return oauth2User;
    }
}
