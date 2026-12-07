package com.itbaizhan.farm_main;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;

/**
 * 智慧农场管理系统主启动类
 * 统一启动多余模块
 */
@SpringBootApplication(scanBasePackages =  {
        "com.itbaizhan.farm_common",
        "com.itbaizhan.farm_system",
        "com.itbaizhan.farm_warehousing",
        "com.itbaizhan.farm_plant"
})
@MapperScan(basePackages =  {
        "com.itbaizhan.farm_system.mapper",
        "com.itbaizhan.farm_warehousing.mapper",
        "com.itbaizhan.farm_plant.mapper"
})
// 启用@PreAuthorize
@EnableGlobalMethodSecurity(prePostEnabled = true)
//启用AOP
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class FarmMainApplication {

    public static void main(String[] args) {
        SpringApplication.run(FarmMainApplication.class, args);
    }

    //分页插件
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        //添加分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
