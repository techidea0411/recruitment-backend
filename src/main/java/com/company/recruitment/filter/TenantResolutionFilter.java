package com.company.recruitment.filter;

import com.company.recruitment.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runs before every request and resolves the current tenant from:
 *  1. X-Tenant-ID header   (highest priority)
 *  2. tenantId claim in the JWT Bearer token (fallback)
 *
 * The resolved tenant is stored in TenantContext and cleared after the request.
 * Tenant schemas are named "tenant_{tenantId}" (e.g. tenant_acme).
 */
@Slf4j
@Component
@Order(1)
public class TenantResolutionFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    // Matches the payload segment of a JWT (3-part dot-separated token)
    private static final Pattern JWT_PATTERN = Pattern.compile("^[^.]+\\.([^.]+)\\.[^.]+$");

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            String tenantId = resolveFromHeader(request);
            if (tenantId == null) {
                tenantId = resolveFromJwt(request);
            }

            if (StringUtils.hasText(tenantId)) {
                // Sanitise: allow only alphanumeric + hyphen/underscore to prevent injection
                if (!tenantId.matches("[a-zA-Z0-9_-]+")) {
                    log.warn("Rejected invalid tenant id '{}'", tenantId);
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid X-Tenant-ID value");
                    return;
                }
                TenantContext.setCurrentTenant(tenantId);
                log.debug("Tenant resolved: '{}'", tenantId);
            }

            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private String resolveFromHeader(HttpServletRequest request) {
        String header = request.getHeader(TENANT_HEADER);
        return StringUtils.hasText(header) ? header.trim() : null;
    }

    private String resolveFromJwt(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7);
        try {
            Matcher m = JWT_PATTERN.matcher(token);
            if (!m.matches()) return null;

            // Decode payload (Base64URL, no signature verification needed here)
            String payloadJson = new String(Base64.getUrlDecoder().decode(padBase64(m.group(1))));
            // Simple regex extraction — avoids pulling in a JSON library just for this
            Pattern p = Pattern.compile("\"tenantId\"\\s*:\\s*\"([^\"]+)\"");
            Matcher mp = p.matcher(payloadJson);
            return mp.find() ? mp.group(1) : null;
        } catch (Exception e) {
            log.debug("Could not extract tenantId from JWT: {}", e.getMessage());
            return null;
        }
    }

    private static String padBase64(String base64Url) {
        int pad = base64Url.length() % 4;
        return pad == 0 ? base64Url : base64Url + "=".repeat(4 - pad);
    }
}
