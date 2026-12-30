package net.mcauth.AuthServer.Util.Database;

import net.mcauth.AuthServer.Main;
import net.minestom.server.network.player.PlayerConnection;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

public class DatabaseCalls {

    private static Main main = Main.getInstance();

    public static Long getUser(UUID uuid) {

        if (main.config.getBoolean("database.local", false)) return 1L;

        try {

            List<Long> ids = main.database.query(
                    "SELECT account_id FROM account_uuids WHERE uuid = ?",
                    rs -> rs.getLong(1),
                    uuid
            );

            if (ids.isEmpty()) {

                ids = main.database.query(
                    """
                    WITH new_account AS (INSERT INTO accounts DEFAULT VALUES RETURNING id)
                    INSERT INTO account_uuids (uuid, account_id)
                    SELECT ?, id FROM new_account
                    RETURNING account_id
                    """,
                    rs -> rs.getLong(1),
                    uuid
                );

            }

            return ids.getFirst();

        } catch (Exception e) {

            main.logger.warn("Failed to check user", e);

        }

        return null;

    }


    public static boolean createToken(UUID uuid, String token, PlayerConnection connection) {

        if (main.config.getBoolean("database.local", false)) return true;

        try {

            Long id = getUser(uuid);

            InetSocketAddress address = (InetSocketAddress) connection.getRemoteAddress();

            String ip = address.getAddress().getHostAddress();

            main.database.update(
                    "INSERT INTO logins (account_id, uuid, token, ip, protocol_version) VALUES (?, ?, ?, ?::inet, ?)",
                    id, uuid, token, ip, connection.getProtocolVersion()
            );

            main.database.set("token:" + token, "true", Duration.ofMinutes(1));

            return true;

        } catch (Exception e) {

            main.logger.warn("Failed to create token", e);

            return false;

        }

    }

}
