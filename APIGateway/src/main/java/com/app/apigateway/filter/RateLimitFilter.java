package com.app.apigateway.filter;

import com.app.apigateway.jwt.JwtUserPrincipal;
import com.app.core.entity.filter.CheckResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final RestClient client;

    Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);
    public RateLimitFilter(@Value("${ratelimiter.url}")
                           String baseUrl){
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(200)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofMillis(300));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        return request.getRequestURI().startsWith("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

            String path = request.getRequestURI();
            String rule;
            int capacity;
            double refillPerSecond;

            if(path.startsWith("/auth/")){
                rule="auth";
                capacity = 5;
                refillPerSecond = 10.0 / 60;
            }else if(path.startsWith("/ai/")){
                rule="ai";
                capacity = 5;
              refillPerSecond = 10.0/60;
            }else{
                rule = "default";
                capacity = 60;
                refillPerSecond = 2.0;
            }

      String who = rule.equals("auth") ? "ip:"+request.getRemoteAddr() : clientKey(request);

            try{
                CheckResponse result = client.post().uri("/ratelimit/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("key", rule+":"+who,
                                "capacity",capacity, "refillPerSecond",
                                refillPerSecond)).retrieve().body(CheckResponse.class);

                if (result != null && !result.isAllowed()) {
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.setHeader("Retry-After", String.valueOf(result.getRetryAfterSeconds()));
                    response.setContentType("application/json");
                    response.getWriter().write("{\"status\":429,\"message\":\"Too many requests. Please retry later.\"}");
                    return;
                }
            }catch (RuntimeException e){
                logger.warn("Rate limiter unavailable, letting the request through");   // fail-open

            }
            filterChain.doFilter(request , response);
    }

    private String clientKey(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtUserPrincipal principal) {
            return "user:" + principal.getUserId();
        }
        return "ip:" + request.getRemoteAddr();
    }
}
