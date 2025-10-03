package co.edu.uptc.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConfig {
    private static HikariDataSource dataSource;

    static {
        try {
            HikariConfig config = new HikariConfig();
            // Configurar la URL JDBC con valores específicos
            String jdbcUrl = "jdbc:mysql://localhost:3306/facturacion_db";;
            config.setJdbcUrl(jdbcUrl);
            config.setUsername("root");  // Nombre de usuario de tu base de datos
            config.setPassword("123456");  // Contraseña de tu base de datos

            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            // Inicializar el dataSource
            dataSource = new HikariDataSource(config);
        } catch (Exception e) {
            throw new RuntimeException("Error initializing the data source", e);
        }
    }

    /*
     Método para obtener la conexión a la base de datos
    */
    public static Connection getConnection() throws SQLException {

        return dataSource.getConnection();
    }
}
