package com.cloudprocure.order.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.security.Principal;

@Component
@Profile({"prod", "gcp"})
public class ProductionActorProvider implements ActorProvider {
    @Override
    public String currentActorEmail() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            Principal principal = attributes.getRequest().getUserPrincipal();
            if (principal != null) return principal.getName();
        }
        return "service@cloudprocure.internal";
    }
}
