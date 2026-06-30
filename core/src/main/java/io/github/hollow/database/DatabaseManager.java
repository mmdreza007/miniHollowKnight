package io.github.hollow.database;

import com.badlogic.gdx.Gdx;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hollow.models.AppModel;

import java.sql.*;

public class DatabaseManager {
    private static final String url = "jdbc:sqlite:game_save.db";
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS game_state (" +
                "id INTEGER PRIMARY KEY CHECK (id = 1), " +
                "json_data TEXT NOT NULL" +
                ");";
            statement.execute(sql);
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void saveToDatabase(AppModel app) {
        String sql = "INSERT OR REPLACE INTO game_state(id, json_data) VALUES(1, ?)";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            String jsonString = mapper.writeValueAsString(app);
            preparedStatement.setString(1, jsonString);
            preparedStatement.executeUpdate();
        } catch (Exception e) {
            Gdx.app.error("DATABASE", "error in saving in database: " + e.getMessage());
        }
    }

    public static AppModel loadFromDatabase() {
        String sql = "SELECT json_data FROM game_state WHERE id = 1";
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            if(resultSet.next()) {
                String jsonString = resultSet.getString("json_data");
                return mapper.readValue(jsonString, AppModel.class);
            }
        }
        catch (Exception e) {
            Gdx.app.error("DATABASE", "error in loading from database :" + e.getMessage());
        }
        return null;
    }
}
