package in.co.princesingh.athlyx.config;
//Dev Only ( In production nginx configuration will have to take care of it

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;
    
    @Value("${file.log-media-upload-dir}")
    private String logMediaUploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/media/profile-photos/**")
                .addResourceLocations("file:" + uploadDir + "/");
        
        registry.addResourceHandler("/media/logs_media/**")
        .addResourceLocations("file:" + logMediaUploadDir + "/");
    }
}
//the above will serve the file at: http://localhost:8081/media/profile-photos/abc.jpg  (DEV ONLY)

//* FOR PRODUCTION FOLLOWING NGINX CONFIG NEEDS TO BE ADDED IN NGINX CONFIGURATION FILE

/*
 * location /media/profile-photos/ {
    alias /opt/athlyx/uploads/profile-photos/;
    autoindex off;
}


sudo nginx -s reload


SO IN PRODUCTION THE PROFIEL WILL BE SERVED AT
https://api.athlyx.com/media/profile-photos/abc.jpg (FOR EXAMPLE)

 */

