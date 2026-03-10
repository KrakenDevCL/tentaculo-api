package cl.krakendev.tentaculo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Componente de migración que se ejecuta una sola vez al iniciar la aplicación.
 * Copia los datos existentes de la columna 'ahorros' a 'saldo_estimado'
 * para los usuarios que aún no tengan el campo saldo_estimado populado.
 */
@Component
public class DataMigrationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataMigrationRunner.class);

    private final JdbcTemplate jdbcTemplate;

    public DataMigrationRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            // Verificar si la columna 'ahorros' existe antes de intentar migrar
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'usuarios' AND column_name = 'ahorros'",
                    Integer.class);

            if (count != null && count > 0) {
                int updated = jdbcTemplate.update(
                        "UPDATE usuarios SET saldo_estimado = ahorros WHERE saldo_estimado IS NULL AND ahorros IS NOT NULL");
                if (updated > 0) {
                    log.info("Migración de datos: {} usuario(s) migrado(s) de 'ahorros' a 'saldo_estimado'", updated);
                }
            }
        } catch (Exception e) {
            log.warn("Migración de datos omitida: {}", e.getMessage());
        }
    }
}
