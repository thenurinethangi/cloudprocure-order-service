package com.cloudprocure.order.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@Profile("!prod & !gcp")
public class DevelopmentActorProvider implements ActorProvider {
    @Override
    public String currentActorEmail() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            HttpServletRequest request = attributes.getRequest();
            String header = request.getHeader("X-Actor-Email");
            if (header != null && !header.isBlank()) return header.trim().toLowerCase();
        }
        return "procurement.officer@example.com";
    }
}
