package controller;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConection {
    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();
        // Actualización de la URL, usuario y contraseña para la BD remota
        config.setJdbcUrl("jdbc:mariadb://195.235.211.197:3306/pii2_ForestShield?useSSL=false&serverTimezone=UTC");
        config.setUsername("db_ASerrghini");
        config.setPassword("22372286");

        // Configuración avanzada del pool de conexiones
        config.setMaximumPoolSize(15); // Máximo de 15 conexiones
        config.setMinimumIdle(3); // Mínimo de 3 conexiones activas
        config.setIdleTimeout(30000); // Tiempo antes de cerrar conexiones inactivas (30s)
        config.setConnectionTimeout(20000); // Máximo de espera para una conexión (20s)
        config.setMaxLifetime(600000); // Vida útil de cada conexión (10 min)
        config.setLeakDetectionThreshold(15000); // Detección de conexiones no cerradas (15s)

        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
