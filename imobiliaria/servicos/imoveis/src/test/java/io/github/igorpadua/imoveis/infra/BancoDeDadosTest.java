package io.github.igorpadua.imoveis.infra;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@SpringBootTest
@Import(PostgresDeTeste.class)
class BancoDeDadosTest {

    @Autowired
    JdbcClient jdbc;

    @Test
    void conectaComoRoleDaAplicacao() {
        String usuario = jdbc.sql("select current_user").query(String.class).single();
        assertThat(usuario).isEqualTo("imoveis_app");
    }

    @Test
    void roleDaAplicacaoNaoIgnoraRls() {
        Map<String, @Nullable Object> atributosDoRole = jdbc.sql(
                        "select rolsuper, rolbypassrls from pg_roles where rolname = current_user")
                .query()
                .singleRow();
        assertThat(atributosDoRole).containsEntry("rolsuper", false).containsEntry("rolbypassrls", false);
    }

    @Test
    void ordenaTextoComoPortugues() {
        Boolean ordenacao = jdbc.sql("select 'é' < 'f'").query(Boolean.class).single();
        assertThat(ordenacao).isFalse();
    }
}
