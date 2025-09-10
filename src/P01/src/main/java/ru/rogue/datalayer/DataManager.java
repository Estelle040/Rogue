package ru.rogue.datalayer;

import org.json.simple.*;
import org.json.simple.parser.*;
import ru.rogue.domain.GameSession;
import ru.rogue.domain.entity.person.MainCharacter;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class DataManager {
    private static final String SAVE_DIR = "src/P01/saves";
    private static final String SAVE_FILE = SAVE_DIR + "/game_progress.json";

    public DataManager() {
        try {
            Files.createDirectories(Paths.get(SAVE_DIR)); // Создаёт папку, если её нет
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public void saveSession(GameSession session) {
        JSONObject gameData = loadJsonFile(); // Загружаем текущее состояние
        JSONArray attempts = (JSONArray) gameData.getOrDefault("attempts", new JSONArray());

        JSONObject sessionData = new JSONObject();
        sessionData.put("player", session.getCharacter().toJson());
        sessionData.put("level", session.getLevel().getIndex());
        sessionData.put("timestamp", getCurrentTimestamp());

        boolean isGameOver = session.getCharacterHealth() <= 0;
        sessionData.put("is_over", isGameOver);
        boolean isWin = session.getLevel().getIndex() > 21;
        sessionData.put("is_win", isWin);
        attempts.add(session.getCharacter().getStatistics().toJson());


        gameData.put("current", sessionData);
        gameData.put("attempts", attempts);

        try (FileWriter file = new FileWriter(SAVE_FILE)) {
            file.write(gameData.toJSONString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadSession(GameSession session) throws IOException, ParseException {
        if (!checkIsValidGame()) return;
        JSONObject gameData = loadJsonFile();

        JSONObject sessionData = (JSONObject) gameData.get("current");

        JSONArray playerArray = (JSONArray) sessionData.get("player");

        JSONObject playerJson = (JSONObject) playerArray.get(0); // Берем первый элемент массива

        try {
            MainCharacter player = MainCharacter.fromJson(playerJson);
            int level = ((Long) sessionData.getOrDefault("level", 1)).intValue();
            session.loadSession(player, level);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean checkIsValidGame() {
        JSONObject gameData = loadJsonFile();
        if (gameData == null) {
            return false;
        }

        JSONObject sessionData = (JSONObject) gameData.get("current");
        if (sessionData == null) {
            return false;
        }
        JSONArray playerArray = (JSONArray) sessionData.get("player");
        if (playerArray == null || playerArray.isEmpty()) {
            return false;
        }
        boolean isOver = ((Boolean) sessionData.get("is_over")).booleanValue();
        if (isOver) return false;


        boolean isWind = ((Boolean) sessionData.get("is_win")).booleanValue();
        if (isWind) return false;
        return true;
    }


    private JSONObject loadJsonFile() {
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(SAVE_FILE)) {
            return (JSONObject) parser.parse(reader);
        } catch (Exception e) {
            return new JSONObject(); // Если файла нет, создаём новый JSON
        }
    }

    private String getCurrentTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        return LocalDateTime.now().format(formatter);
    }

    public ArrayList<String> getAttemptsInfo() throws IOException, ParseException {
        ArrayList<String> attemptsList = new ArrayList<>();
        JSONObject gameData = loadJsonFile();
        if (gameData == null) {
            return attemptsList;
        }

        JSONArray attemptsArray = (JSONArray) gameData.get("attempts");
        if (attemptsArray == null || attemptsArray.isEmpty()) {
            return attemptsList;
        }
        for (Object attemptObj : attemptsArray) {
            JSONArray attemptStatsArray = (JSONArray) attemptObj; // Это массив с одним объектом статистики
            if (!attemptStatsArray.isEmpty()) {
                JSONObject statsJson = (JSONObject) attemptStatsArray.get(0); // Берем первый объект

                // Формируем строку с информацией
                String attemptInfo = String.format(
                        "| %7d | %7d | %14d | %16d | %14d |",
                        ((Long) statsJson.get("level")).intValue(),
                        ((Long) statsJson.get("gold")).intValue(),
                        ((Long) statsJson.get("success_hits")).intValue(),
                        ((Long) statsJson.get("enemies_defeated")).intValue(),
                        ((Long) statsJson.get("steps_taken")).intValue()
                );
                attemptsList.add((String) statsJson.get("name"));
                attemptsList.add(attemptInfo);
            }
        }
        return attemptsList;
    }

}
