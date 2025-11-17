package com.rs4j.orderservice;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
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
import java.util.concurrent.CompletableFuture;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final RestTemplate restTemplate;

    @Value("${service.url.product-service}")
    private String productServiceUrl;

    public OrderService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

//    @TimeLimiter(name = "productService", fallbackMethod = "fallbackTimelimiter")
//    @Retry(name = "productService", fallbackMethod = "fallbackRetry")
//    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackCB")
//    public String getOrder() {
//        log.info("Calling productService: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//        String s = restTemplate.getForObject(productServiceUrl + "/products", String.class);
//        return "Orders: " + s;
//    }
//
//    public String fallbackCB(Throwable ex) {
//        log.error("Circuit Breaker Open! Falling back to CB method.", ex);
//        return "Fallback CB";
//    }
//
//    public String fallbackRetry(Throwable ex) {
//        log.error("Retry exhausted all attempts. Falling back to Retry method.", ex);
//        return "Fallback Retry";
//    }
//
//    public String fallbackTimelimiter(Throwable ex) {
//        log.error("Timelimiter waited too long. Falling back to Timelimiter method.", ex);
//        return "Fallback Timelimiter";
//    }


    @Retry(name = "productService", fallbackMethod = "fallbackRetry")
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackCB")
    @RateLimiter(name = "productService", fallbackMethod = "fallbackRateLimiter")
    @Bulkhead(name = "productService", fallbackMethod = "fallbackBulkhead", type = Bulkhead.Type.THREADPOOL)
    @TimeLimiter(name = "productService", fallbackMethod = "fallbackTimelimiter")
    public CompletableFuture<String> getOrder() {
        log.info("Calling productService");

        return CompletableFuture.supplyAsync(() -> {
            String s = restTemplate.getForObject(productServiceUrl + "/products", String.class);
            return "Orders: " + s;
        });
    }

    public CompletableFuture<String> fallbackTimelimiter(Throwable ex) {
        log.error("Timelimiter waited too long. Falling back to Timelimiter method.", ex);
        return CompletableFuture.completedFuture("Fallback Timelimiter");
    }

    public CompletableFuture<String> fallbackRetry(Throwable ex) {
        log.error("Retry exhausted all attempts. Falling back to Retry method.", ex);
        return CompletableFuture.completedFuture("Fallback Retry");
    }

    public CompletableFuture<String> fallbackCB(Throwable ex) {
        log.error("Circuit Breaker Open! Falling back to CB method.", ex);
        return CompletableFuture.completedFuture("Fallback CircuitBreaker");
    }

    public CompletableFuture<String> fallbackRateLimiter(Throwable ex) {
        log.error("Rate Limiter's token all gone! Falling back to RateLimiter method.", ex);
        return CompletableFuture.completedFuture("Fallback RateLimiter");
    }
    public CompletableFuture<String> fallbackBulkhead(Throwable ex) {
        log.error("Bulkhead limit reached! Falling back to Bulkhead method.", ex);
        return CompletableFuture.completedFuture("Fallback RateLimiter");
    }
}


//    @Retry(name = "productService")
//    @RateLimiter(name = "productService")
//    @TimeLimiter(name = "productService")