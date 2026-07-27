package kr.ac.knue.performance.common;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("kr.ac.knue.performance.common.persistence")
public class CommonFoundationApplication {
    public static void main(String[] args) {
        SpringApplication.run(CommonFoundationApplication.class, args);
    }
}
