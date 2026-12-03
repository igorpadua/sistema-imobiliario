package io.github.igorpadua.imoveis;

import io.github.igorpadua.imoveis.infra.PostgresDeTeste;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(PostgresDeTeste.class)
class ImoveisApplicationTests {

    @Test
    void contextLoads() {}
}
