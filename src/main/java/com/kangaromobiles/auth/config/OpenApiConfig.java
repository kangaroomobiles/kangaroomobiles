package com.kangaromobiles.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import static com.kangaromobiles.auth.constants.GenericConstants.TITLE;
import static com.kangaromobiles.auth.constants.GenericConstants.VERSION;
import static com.kangaromobiles.auth.constants.GenericConstants.DESCRIPTION;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI customOpenAPI() {
		return new OpenAPI().info(new Info().title(TITLE).version(VERSION).description(DESCRIPTION));
	}
}
