package com.curtain;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 窗帘定制化与管理系统 - 启动类
 * 基于SpringBoot框架的窗帘定制化与管理平台
 */
@SpringBootApplication
@MapperScan("com.curtain.mapper")
public class CurtainApplication {

    public static void main(String[] args) {
        SpringApplication.run(CurtainApplication.class, args);
        System.out.println("==========================================");
        System.out.println("  窗帘定制化与管理系统启动成功！");
        System.out.println("  后端地址: http://localhost:8091");
        System.out.println("==========================================");
    }
}
