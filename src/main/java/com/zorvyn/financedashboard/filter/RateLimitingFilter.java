package com.zorvyn.financedashboard.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zorvyn.financedashboard.config.RateLimitProperties;
import com.zorvyn.financedashboard.dto.response.ErrorResponse;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingFilter.class);

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final RateLimitProperties rateLimitProperties;
    private final ObjectMapper objectMapper;

    public RateLimitingFilter(RateLimitProperties rateLimitProperties, ObjectMapper objectMapper) {
        this.rateLimitProperties = rateLimitProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String key = request.getRemoteAddr();
        Bucket bucket = buckets.computeIfAbsent(key, ignored -> buildBucket());
        if (!bucket.tryConsume(1)) {
            logger.warn("Rate limit exceeded for IP={}", key);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getWriter(), new ErrorResponse(
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "Too many requests",
                    Collections.emptyMap(),
                    LocalDateTime.now(),
                    request.getRequestURI()
            ));
            return;
        }
        filterChain.doFilter(request, response);
    }

    private Bucket buildBucket() {
        Bandwidth limit = Bandwidth.classic(
                rateLimitProperties.capacity(),
                Refill.greedy(rateLimitProperties.capacity(), Duration.ofMinutes(rateLimitProperties.durationMinutes()))
        );
        return Bucket.builder().addLimit(limit).build();
    }
}
