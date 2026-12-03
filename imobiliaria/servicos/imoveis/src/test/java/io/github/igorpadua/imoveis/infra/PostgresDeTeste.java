package io.github.igorpadua.imoveis.infra;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class PostgresDeTeste {

    private static final String IMOVEIS_DONO_SENHA = "password";
    private static final String IMOVEIS_APP_SENHA = "passOther";
    private static final String ARGUMENTOS_INICIALIZACAO = "--locale-provider=icu --icu-locale=pt-BR";

    @Bean
    @SuppressWarnings("resource")
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer(
                        DockerImageName.parse("postgis/postgis:18-3.6-alpine").asCompatibleSubstituteFor("postgres"))
                .withCopyFileToContainer(
                        MountableFile.forHostPath("../../infra/postgres/docker-entrypoint-initdb.d/01-imoveis.sql"),
                        "/docker-entrypoint-initdb.d/01-imoveis.sql")
                .withEnv("DB_PASSWORD_IMOVEIS_DONO", IMOVEIS_DONO_SENHA)
                .withEnv("DB_PASSWORD_IMOVEIS_APP", IMOVEIS_APP_SENHA)
                .withEnv("POSTGRES_INITDB_ARGS", ARGUMENTOS_INICIALIZACAO);
    }

    @Bean
    DynamicPropertyRegistrar propriedadesDoBanco(PostgreSQLContainer postgres) {
        return (propriedades) -> {
            propriedades.add(
                    "spring.datasource.url",
                    () -> "jdbc:postgresql://" + postgres.getHost() + ":"
                            + postgres.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT) + "/imoveis");
            propriedades.add("spring.datasource.username", () -> "imoveis_app");
            propriedades.add("spring.datasource.password", () -> IMOVEIS_APP_SENHA);
            propriedades.add("spring.flyway.user", () -> "imoveis_dono");
            propriedades.add("spring.flyway.password", () -> IMOVEIS_DONO_SENHA);
        };
    }
}
