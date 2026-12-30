package net.mcauth.AuthServer.Util.Database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;
import net.mcauth.AuthServer.Main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static Main main = Main.getInstance();

    private HikariDataSource postgresSource;
    private RedisClient redisClient;
    private StatefulRedisConnection<String, String> redisConnection;

    public void init() {

        if (main.config.getBoolean("database.local", false)) return;

        // Postgres

        HikariConfig config = new HikariConfig();

        String postgresqlHost = main.config.getString("database.postgres.host");
        int postgresqlPort = main.config.getInt("database.postgres.port");
        String postgresqlDb = main.config.getString("database.postgres.db");

        config.setJdbcUrl("jdbc:postgresql://" + postgresqlHost + ":" + postgresqlPort + "/" + postgresqlDb);
        config.setUsername(main.config.getString("database.postgres.user"));
        config.setPassword(main.config.getString("database.postgres.password"));
        config.setMaximumPoolSize(10);

        // Redis

        RedisURI.Builder redisUri = RedisURI.builder()
                .withHost(main.config.getString("database.redis.host"))
                .withPort(main.config.getInt("database.redis.port"));

        String password = main.config.getString("database.redis.password");
        if (password != null && !password.isEmpty()) {
            redisUri.withPassword(password.toCharArray());
        }

        try {

            postgresSource = new HikariDataSource(config);

            redisClient = RedisClient.create(redisUri.build());
            redisConnection = redisClient.connect();

        } catch (Exception e) {

            main.logger.info(main.lang.getString("startup.init.database.error", "Failed to initialize db!"), e);

        }

        main.logger.info(main.lang.getString("startup.init.database.success", "Database initialized!"));

    }

    public RedisCommands<String, String> commands() {

        return redisConnection.sync();

    }

    @FunctionalInterface
    public interface RowMapper<T> {

        T map(ResultSet rs) throws SQLException;

    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) throws SQLException {

        try (Connection conn = postgresSource.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            bind(stmt, params);

            try (ResultSet rs = stmt.executeQuery()) {

                List<T> results = new ArrayList<>();

                while (rs.next()) {

                    results.add(mapper.map(rs));

                }

                return results;

            }

        }

    }

    public int update(String sql, Object... params) throws SQLException {

        if (main.config.getBoolean("database.local", false)) return 1;

        try (Connection conn = postgresSource.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            bind(stmt, params);
            return stmt.executeUpdate();

        }

    }

    private void bind(PreparedStatement stmt, Object... params) throws SQLException {

        if (main.config.getBoolean("database.local", false)) return;

        for (int i = 0; i < params.length; i++) {

            stmt.setObject(i + 1, params[i]);

        }

    }

    public void set(String key, String value) {

        if (main.config.getBoolean("database.local", false)) return;
        redisConnection.sync().set(key, value);

    }

    public void set(String key, String value, Duration ttl) {

        if (main.config.getBoolean("database.local", false)) return;

        redisConnection.sync().setex(key, ttl.toSeconds(), value);

    }

    public String get(String key) {

        if (main.config.getBoolean("database.local", false)) return "meow";

        return redisConnection.sync().get(key);

    }

    public boolean delete(String key) {

        if (main.config.getBoolean("database.local", false)) return true;

        return redisConnection.sync().del(key) > 0;

    }

    public boolean exists(String key) {

        if (main.config.getBoolean("database.local", false)) return true;

        return redisConnection.sync().exists(key) > 0;

    }

    public void close() {

        if (main.config.getBoolean("database.local", false)) return;

        main.logger.info(main.lang.getString("shutdown.database", "Closing connections..."));

        if (postgresSource != null) {

            postgresSource.close();

        }

        if (redisConnection != null) redisConnection.close();
        if (redisClient != null) redisClient.shutdown();

    }

}
