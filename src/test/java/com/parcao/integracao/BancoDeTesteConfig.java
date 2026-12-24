package com.parcao.integracao;

import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.List;

@TestConfiguration
class BancoDeTesteConfig {

    private static final List<String> SCHEMA_DE_TESTE = List.of("parcao_test");

    @Bean
    FlywayMigrationStrategy recriaSomenteSchemaDeTeste() {
        return flyway -> {
            List<String> schemas = List.of(flyway.getConfiguration().getSchemas());
            if (!SCHEMA_DE_TESTE.equals(schemas)) {
                throw new IllegalStateException("Recusado: so o schema parcao_test pode ser limpo, recebido " + schemas);
            }
            flyway.clean();
            flyway.migrate();
        };
    }
}
