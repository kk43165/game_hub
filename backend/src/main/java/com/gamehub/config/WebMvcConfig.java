package com.gamehub.config;

import com.gamehub.security.AdminInterceptor;
import com.gamehub.security.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // JWT 拦截器：需要登录的接口
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/**",           // 登录注册
                        "/games/**",          // 游戏相关（公开）
                        "/news/**",           // 资讯（公开）
                        "/recommend/random",  // 随机推荐（公开）
                        "/doc.html",          // Knife4j
                        "/swagger-resources/**",
                        "/v2/api-docs/**",
                        "/webjars/**",
                        "/error"
                );

        // 管理员拦截器：后台管理接口
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**");
    }
}
