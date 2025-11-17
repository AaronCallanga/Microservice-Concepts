package com.rs4j.productservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    public String getProduct() {
        log.info("Product Service - getProduct: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        throw new RuntimeException();
//        try {
//
//            Thread.sleep(6000);
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//        return "Soap";
    }
}
