package com.rs4j.orderservice;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final RestTemplate restTemplate;

    @Value("${service.url.product-service}")
    private String productServiceUrl;

    public OrderService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Retry(name = "productService", fallbackMethod = "fallbackRetry")
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackCB")
    public String getOrder() {
        log.info("Calling productService: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        String s = restTemplate.getForObject(productServiceUrl + "/products", String.class);
        return "Orders: " + s;
    }

    public String fallbackCB(Throwable ex) {
        log.error("Circuit Breaker Open! Falling back to CB method.", ex);
        return "Fallback CB";
    }

    public String fallbackRetry(Throwable ex) {
        log.error("Retry exhausted all attempts. Falling back to Retry method.", ex);
        return "Fallback Retry";
    }
}


//    @Retry(name = "productService")
//    @RateLimiter(name = "productService")
//    @TimeLimiter(name = "productService")