package com.education.keycloak.service;

import com.education.keycloak.dto.KeycloakUser;
import com.education.keycloak.dto.UserCreateRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class KeycloakAdminService {

    @Value("${keycloak.base-url}")
    private String keycloakBaseUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;

    private final RestTemplate restTemplate;

    public KeycloakAdminService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @SuppressWarnings("unchecked")
    private String getAdminToken() {
        String tokenUrl = keycloakBaseUrl + "/realms/master/protocol/openid-connect/token";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", "admin-cli");
        body.add("username", adminUsername);
        body.add("password", adminPassword);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);
        Map<String, Object> response = restTemplate.postForObject(tokenUrl, entity, Map.class);
        return (String) response.get("access_token");
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getAdminToken());
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    public List<KeycloakUser> getUsersByRole(String roleName) {
        String url = keycloakBaseUrl + "/admin/realms/" + realm + "/roles/" + roleName + "/users";
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<List<KeycloakUser>> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {});
        return response.getBody() != null ? response.getBody() : Collections.emptyList();
    }

    public KeycloakUser getUserById(String userId) {
        String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId;
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        return restTemplate.exchange(url, HttpMethod.GET, entity, KeycloakUser.class).getBody();
    }

    public List<KeycloakUser> getAllUsers() {
        String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users?max=100";
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<List<KeycloakUser>> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {});
        return response.getBody() != null ? response.getBody() : Collections.emptyList();
    }

    public String createUser(UserCreateRequest request) {
        String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users";

        Map<String, Object> credential = new HashMap<>();
        credential.put("type", "password");
        credential.put("value", request.getPassword());
        credential.put("temporary", false);

        Map<String, Object> userBody = new HashMap<>();
        userBody.put("username", request.getUsername());
        userBody.put("firstName", request.getFirstName());
        userBody.put("lastName", request.getLastName());
        userBody.put("email", request.getEmail());
        userBody.put("enabled", true);
        userBody.put("emailVerified", true);
        userBody.put("credentials", List.of(credential));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(userBody, authHeaders());

        try {
            ResponseEntity<Void> response = restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);
            String location = response.getHeaders().getFirst(HttpHeaders.LOCATION);
            String userId = location.substring(location.lastIndexOf("/") + 1);
            assignRole(userId, request.getRole());
            return userId;
        } catch (HttpClientErrorException.Conflict e) {
            throw new RuntimeException("用户名 '" + request.getUsername() + "' 已存在");
        }
    }

    @SuppressWarnings("unchecked")
    private void assignRole(String userId, String roleName) {
        String roleUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/roles/" + roleName;
        HttpEntity<Void> roleEntity = new HttpEntity<>(authHeaders());
        Map<String, Object> roleRep = restTemplate.exchange(
                roleUrl, HttpMethod.GET, roleEntity, Map.class).getBody();

        String mappingUrl = keycloakBaseUrl + "/admin/realms/" + realm
                + "/users/" + userId + "/role-mappings/realm";
        HttpEntity<List<Map<String, Object>>> mappingEntity =
                new HttpEntity<>(List.of(roleRep), authHeaders());
        restTemplate.exchange(mappingUrl, HttpMethod.POST, mappingEntity, Void.class);
    }

    public void deleteUser(String userId) {
        String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId;
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }
}
