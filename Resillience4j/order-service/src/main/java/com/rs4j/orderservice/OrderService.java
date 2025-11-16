package com.rs4j.orderservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderService {
    private final RestTemplate restTemplate;

    @Value("${service.url.product-service}")
    private String productServiceUrl;

    public OrderService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getOrder() {
        String s = restTemplate.getForObject(productServiceUrl + "/products", String.class);
        return "Orders: " + s;
    }
}
