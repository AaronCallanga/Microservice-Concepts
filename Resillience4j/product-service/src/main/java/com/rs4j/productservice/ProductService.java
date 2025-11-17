package com.rs4j.productservice;

import org.springframework.stereotype.Service;

@Service
public class ProductService {
    public String getProduct() {
        throw new RuntimeException();
//        try {
//
//            //Thread.sleep(5000);
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
//        return "Soap";
    }
}
