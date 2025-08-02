package dev.mksingh.spring_security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Arrays;

@Component
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    private List<String> publicEndpoints = Arrays.asList(
            "/users/register",
            "/users/login");

    public List<String> getPublicEndpoints() {
        return publicEndpoints;
    }

    public void setPublicEndpoints(List<String> publicEndpoints) {
        this.publicEndpoints = publicEndpoints;
    }

    public String[] getPublicEndpointsArray() {
        return publicEndpoints.toArray(new String[0]);
    }

}
