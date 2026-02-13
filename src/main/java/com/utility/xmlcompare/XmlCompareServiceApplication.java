package com.utility.xmlcompare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class XmlCompareServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(XmlCompareServiceApplication.class, args);
    }

}
