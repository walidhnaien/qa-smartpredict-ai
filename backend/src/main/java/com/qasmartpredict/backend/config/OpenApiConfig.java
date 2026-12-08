package com.qasmartpredict.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI qaSmartPredictOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("QA SmartPredict AI - REST API")
                .version("4.0.8")
                .description(
                    "Plateforme intelligente d'assurance qualité logicielle. "
                    + "Calcul des KPI et du QIS, intégration SonarQube, "
                    + "gestion des releases et orchestration multi-agents IA "
                    + "avec Llama, Gemma et Qwen."
                )
                .contact(new Contact()
                    .name("QA SmartPredict AI - PFE 2026")
                )
            );
    }
}
