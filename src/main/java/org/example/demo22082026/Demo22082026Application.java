package org.example.demo22082026;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(excludeName = {"org.springframework.ai.model.openai.autoconfigure.OpenAiChatAutoConfiguration"})
public class Demo22082026Application {

    public static void main(String[] args) {
        SpringApplication.run(Demo22082026Application.class, args);
    }

}
