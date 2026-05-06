package com.ershou;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author ershou
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class ErShouApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(ErShouApplication.class, args);
        System.out.println("二手交易平台服务启动");
    }
}
