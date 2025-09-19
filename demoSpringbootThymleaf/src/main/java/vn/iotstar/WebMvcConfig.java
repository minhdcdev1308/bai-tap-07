package vn.iotstar;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Khi truy cập /external-images/** sẽ map tới folder ngoài project
        registry.addResourceHandler("/external-images/**")
                .addResourceLocations("file:///F:/HK1_25_26/LTWEB/uploads/Category");
    }
}
