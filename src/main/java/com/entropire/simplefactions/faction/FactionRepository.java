package com.entropire.simplefactions.faction;

import com.entropire.simplefactions.database.SqlLike;
import com.entropire.simplefactions.objects.Pageable;
import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.ChatMode;
import com.entropire.simplefactions.player.FactionPlayer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FactionRepository {
    public Result<Faction> save(Connection connection, Faction faction) {
        UUID uuid = faction.uuid() == null ? UUID.randomUUID() : faction.uuid();

        Faction created = new Faction(
            uuid,
            faction.name(),
            faction.color(),
            faction.ownerUUID(),
            null,
            true,
            null
            );

        try (PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO factions (uuid, name, color, owner_uuid) VALUES (?, ?, ?, ?)")) {
            preparedStatement.setString(1, created.uuid().toString());
            preparedStatement.setString(2, faction.name().value());
            preparedStatement.setString(3, faction.color().value());
            preparedStatement.setString(4, faction.ownerUUID().toString());
            preparedStatement.executeUpdate();
        }
        catch (SQLException e) {
            String message = e.getMessage().toLowerCase();

            if (message.contains("unique constraint failed: factions.owner_uuid")) {
                return new Result.Failure<>("You already own a faction.");
            }
            if (message.contains("unique constraint failed: factions.name")) {
                return new Result.Failure<>("That faction name is already taken.");
            }
            return new Result.Error<>("Failed to save faction", e);
        }

        return new Result.Success<>(created);
    }

    public Result<Boolean> delete(Connection connection, UUID uuid) {
        try (PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM factions WHERE uuid IS ? ")) {
            preparedStatement.setString(1, uuid.toString());
            preparedStatement.execute();
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to delete faction with uuid: '" + uuid.toString() + "'", e);
        }

        return new Result.Success<>(true);
    }

    public Result<List<Faction>> getFactions(Connection connection, Pageable<Faction> pageable){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM factions ORDER BY last_activity DESC LIMIT ? OFFSET ?")) {
            preparedStatement.setInt(1, pageable.itemsPerPage());
            preparedStatement.setInt(2, pageable.currentPage() * pageable.itemsPerPage());

            try (ResultSet rs = preparedStatement.executeQuery()) {
                List<Faction> factions = new ArrayList<>();

                while (rs.next()) {
                    factions.add(mapFaction(rs));
                }

                return new Result.Success<>(factions);
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve factions", e);
        }
    }

    public Result<Integer> getFactionsCount(Connection connection){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT COUNT(*) FROM factions");
             ResultSet rs = preparedStatement.executeQuery()) {
            return new Result.Success<>(rs.next() ? rs.getInt(1) : 0);
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve faction count", e);
        }
    }

    public Result<Optional<FactionPlayer>> findOwner(Connection connection, String factionName){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT p.* FROM factions f JOIN players p ON p.uuid = f.owner_uuid WHERE f.name = ?")) {
            preparedStatement.setString(1, factionName);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return new Result.Success<>(rs.next() ? Optional.of(mapPlayer(rs)) : Optional.empty());
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve owner of faction", e);
        }
    }

    public Result<List<String>> getFactionNames(Connection connection, Pageable<String> pageable, String contains){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT name FROM factions WHERE name LIKE ? ESCAPE '\\' LIMIT ? OFFSET ?")) {
            preparedStatement.setString(1, SqlLike.startsWith(contains));
            preparedStatement.setInt(2, pageable.itemsPerPage());
            preparedStatement.setInt(3, pageable.currentPage() * pageable.itemsPerPage());

            try (ResultSet rs = preparedStatement.executeQuery()) {
                List<String> factionNames = new ArrayList<>();

                while (rs.next()) {
                    factionNames.add(rs.getString("name"));
                }

                return new Result.Success<>(factionNames);
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve factions", e);
        }
    }

    public Result<Optional<Faction>> findByName(Connection connection, String factionName){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM factions WHERE name = ?")) {
            preparedStatement.setString(1, factionName);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return new Result.Success<>(rs.next() ? Optional.of(mapFaction(rs)) : Optional.empty());
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve faction " + factionName, e);
        }
    }

    public Result<Optional<Faction>> findByUuid(Connection connection, UUID factionUuid) {
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM factions WHERE uuid = ?")) {
            preparedStatement.setString(1, factionUuid.toString());

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return new Result.Success<>(rs.next() ? Optional.of(mapFaction(rs)) : Optional.empty());
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve faction " + factionUuid, e);
        }
    }

    public Result<List<FactionPlayer>> getFactionMembers(Connection connection, String factionName, Pageable<FactionPlayer> pageable){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT p.* FROM factions f JOIN faction_memberships m ON m.faction_uuid = f.uuid JOIN players p ON p.uuid = m.player_uuid WHERE f.name = ? ORDER BY m.role = 'OWNER' DESC, p.username LIMIT ? OFFSET ?")){
            preparedStatement.setString(1, factionName);
            preparedStatement.setInt(2, pageable.itemsPerPage());
            preparedStatement.setInt(3, pageable.currentPage() * pageable.itemsPerPage());

            try (ResultSet rs = preparedStatement.executeQuery()) {
                List<FactionPlayer> factionPlayers = new ArrayList<>();

                while (rs.next()) {
                    factionPlayers.add(mapPlayer(rs));
                }

                return new Result.Success<>(factionPlayers);
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve faction Members", e);
        }
    }

    public Result<Boolean> setFactionName(Connection connection, UUID factionUUID, String newName){
        try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE factions SET name = ? WHERE uuid = ?")){
            preparedStatement.setString(1, newName);
            preparedStatement.setString(2, factionUUID.toString());

            if (preparedStatement.executeUpdate() == 0) {
                return new Result.Failure<>("Your faction no longer exists.");
            }
        }
        catch (SQLException e) {
            if (e.getMessage().toLowerCase().contains("unique constraint failed: factions.name")) {
                return new Result.Failure<>("That faction name is already taken.");
            }
            return new Result.Error<>("Failed to set new faction name", e);
        }

        return new Result.Success<>(true);
    }

    public Result<Boolean> setFactionColor(Connection connection, UUID factionUUID, String newColor){
        try (PreparedStatement preparedStatement = connection.prepareStatement("UPDATE factions SET color = ? WHERE uuid = ?")){
            preparedStatement.setString(1, newColor);
            preparedStatement.setString(2, factionUUID.toString());

            if (preparedStatement.executeUpdate() == 0) {
                return new Result.Failure<>("Your faction no longer exists.");
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to set new faction color", e);
        }

        return new Result.Success<>(true);
    }


    public Result<Integer> getFactionMembersCount(Connection connection, String factionName){
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT COUNT(*) FROM faction_memberships m JOIN factions f ON f.uuid = m.faction_uuid WHERE f.name = ?")) {
            preparedStatement.setString(1, factionName);

            try (ResultSet rs = preparedStatement.executeQuery()) {
                return new Result.Success<>(rs.next() ? rs.getInt(1) : 0);
            }
        }
        catch (SQLException e) {
            return new Result.Error<>("Failed to retrieve faction members count", e);
        }
    }

    private static Faction mapFaction(ResultSet rs) throws SQLException {
        return new Faction(
                UUID.fromString(rs.getString("uuid")),
                new FactionName(rs.getString("name")),
                new FactionColor(rs.getString("color")),
                UUID.fromString(rs.getString("owner_uuid")),
                Instant.ofEpochMilli(rs.getLong("created_at")),
                rs.getBoolean("is_active"),
                Instant.ofEpochMilli(rs.getLong("last_activity"))
        );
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
