package com.prmgpregistrationsmi.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class EnumDeserializerConfiguration {

    // TODO We're not certain if this is ever used. Should this be replaced by an application.yml configuration?
    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapper
                .builder()
                .enable(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
                .build();
    }
}