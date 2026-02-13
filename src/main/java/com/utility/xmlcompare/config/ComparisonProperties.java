package com.utility.xmlcompare.config;

import java.util.Map;
import java.util.HashMap;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "comparison")
@Data
public class ComparisonProperties {

    private ApiConfig api1;
    private ApiConfig api2;
    private DocumentConfig document;

    @Data
    public static class ApiConfig {
        private String url;
        private String username;
        private String password;
        private boolean ignoreElementPrefix = false;
        private Map<String, String> headers = new HashMap<>();
        private String requestBodyFile;
        private String idPath;
    }

    @Data
    public static class DocumentConfig {
        private String rootPath;
    }
}
