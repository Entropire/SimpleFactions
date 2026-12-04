package com.entropire.simplefactions.player;

import com.entropire.simplefactions.objects.Result;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FactionPlayerRepository {
    public Result<Boolean> saveIfNotExists(Connection connection, FactionPlayer player) {
        try (PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO players (uuid, username) VALUES (?, ?) on CONFLICT(uuid) DO UPDATE SET username = excluded.username")) {
            preparedStatement.setString(1, player.uuid().toString());
            preparedStatement.setString(2, player.username());
            preparedStatement.execute();
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to save player", e);
        }

        return new Result.Success<>(true);
    }

    public Result<Boolean> updatePlayerLastSeen(Connection connection, UUID uuid, Instant lastSeen){
        try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE players SET last_seen = ? WHERE uuid = ?")) {
            preparedStatement.setLong(1, lastSeen.toEpochMilli());
            preparedStatement.setString(2, uuid.toString());
            preparedStatement.execute();
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to update lastseen value of player: " + uuid, e);
        }

        return new Result.Success<>(true);
    }

    public Result<Optional<FactionPlayer>> getByUuid(Connection connection, UUID uuid){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM players WHERE uuid = ?")) {
            preparedStatement.setString(1, uuid.toString());

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return new Result.Success<>(rs.next() ? Optional.of(mapPlayer(rs)) : Optional.empty());
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve player with uuid " + uuid.toString(), e);
        }
    }

    public Result<Optional<FactionPlayer>> findByUsername(Connection connection, String username){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM players WHERE username = ? COLLATE NOCASE")) {
            preparedStatement.setString(1, username);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return new Result.Success<>(rs.next() ? Optional.of(mapPlayer(rs)) : Optional.empty());
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve player with username " + username, e);
        }
    }

    private static FactionPlayer mapPlayer(ResultSet rs) throws SQLException {
        return new FactionPlayer(
                UUID.fromString(rs.getString("uuid")),
                rs.getString("username"),
                ChatMode.valueOf(rs.getString("chat_mode")),
                Instant.ofEpochMilli(rs.getLong("last_seen"))
        );
    }
}
