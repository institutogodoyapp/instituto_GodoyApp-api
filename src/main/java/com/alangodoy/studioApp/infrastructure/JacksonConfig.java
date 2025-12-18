package com.alangodoy.studioApp.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilder jacksonBuilder() {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        builder.simpleDateFormat("dd/MM/yyyy");
        builder.serializers(new LocalDateSerializer(formatter));
        builder.deserializers(new LocalDateDeserializer(formatter));

        JavaTimeModule javaTimeModule = new JavaTimeModule();

        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("HH:mm");
        javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(formatter2));
        javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(formatter2));

        builder.modules(new JavaTimeModule(), javaTimeModule);

        return builder;
    }

    @Bean
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        return builder.build();
    }
}