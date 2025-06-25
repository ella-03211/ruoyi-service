//package com.ruoyi.quartz.config;
//
//import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
//import org.springframework.boot.autoconfigure.quartz.QuartzDataSource;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import javax.sql.DataSource;
//
//@Configuration
//public class QuartzDataSourceConfig {
//
//    /**
//     * 创建专用于Quartz的Druid数据源
//     * 配置前缀与application.yml中的spring.datasource.druid一致
//     */
//    @Bean
//    @QuartzDataSource  // 关键注解：标记这是Quartz专用数据源
//    @ConfigurationProperties(prefix = "spring.datasource.druid")
//    public DataSource quartzDataSource() {
//        return DruidDataSourceBuilder.create().build();
//    }
//}