package edu.it25102240.ipet.config;

import edu.it25102240.ipet.error.ApiException;
import edu.it25102240.ipet.privacy.ClientIdentityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    private final RateLimitService rateLimitService;
    private final ClientIdentityService clientIdentityService;

    public RateLimitInterceptor(RateLimitService rateLimitService,
                                ClientIdentityService clientIdentityService) {
        this.rateLimitService = rateLimitService;
        this.clientIdentityService = clientIdentityService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String clientHash = clientIdentityService.hashAddress(request.getRemoteAddr());
        if (!rateLimitService.tryConsume(clientHash)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded",
                "You have reached the limit of 20 POST requests per minute.");
        }
        return true;
    }
}
