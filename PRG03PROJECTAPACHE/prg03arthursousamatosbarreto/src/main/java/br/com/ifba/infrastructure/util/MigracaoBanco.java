package br.com.ifba.infrastructure.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.flywaydb.core.Flyway;

public class MigracaoBanco {

    public static void executar() throws IOException {
        Properties config = new Properties();
        try (InputStream in = MigracaoBanco.class.getResourceAsStream("/db.properties")) {
            config.load(in);
        }
        Flyway.configure()
                .dataSource(config.getProperty("db.url"),
                            config.getProperty("db.user"),
                            config.getProperty("db.password"))
                .load()
                .migrate();
    }
}