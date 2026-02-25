package com.rental;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.rental.mapper") // 扫描 Mapper 接口
public class ApartmentRentalSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApartmentRentalSystemApplication.class, args);
    }

}