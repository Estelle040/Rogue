package ru.rogue.domain.entity.person;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

/** Статистика прохождения */
public class Statistics {

    /** Имя персонажа */
    private final String name;
    /** Собрано сокровищ */
    private int gold;
    /** Достигнутый уровень */
    private int levelAchieved;
    /** Количество побежденных противников */
    private int enemiesDefeated;
    /** Количество съеденной еды */
    private int foodEaten;
    /** Количество выпитых эликсиров */
    private int potionsConsumed;
    /** Количество прочитанных свитков */
    private int readScrolls;
    /** Количество нанесенных ударов (персонажем) */
    private int successHits;
    /** Количество пропущенных ударов (от противников) */
    private int hitsMissed;
    /** Количество пройденных клеток */
    private int stepsTaken;

    public Statistics(String name) {
        this.name = name;
        gold = 0;
        levelAchieved = 1;
        enemiesDefeated = 0;
        foodEaten = 0;
        potionsConsumed = 0;
        readScrolls = 0;
        successHits = 0;
        hitsMissed = 0;
        stepsTaken = 0;
    }

    public Statistics(String name, int gold, int levelAchieved, int enemiesDefeated,
                      int foodEaten, int potionsConsumed, int readScrolls,
                      int successHits, int hitsMissed, int stepsTaken) {
        this.name = name;
        this.gold = gold;
        this.levelAchieved = levelAchieved;
        this.enemiesDefeated = enemiesDefeated;
        this.foodEaten = foodEaten;
        this.potionsConsumed = potionsConsumed;
        this.readScrolls = readScrolls;
        this.successHits = successHits;
        this.hitsMissed = hitsMissed;
        this.stepsTaken = stepsTaken;
    }

    /**
     * Обновление суммы собранных сокровищ
     */
    public void updateGold(MainCharacter character) {
        gold = character.getGold();
    }

    /**
     * Увеличение достигнутого уровня
     */
    public void plusLevelAchieved() {
        levelAchieved++;
    }

    /**
     * Увеличение количества побежденных противников
     */
    public void plusEnemiesDefeated() {
        enemiesDefeated++;
    }

    /**
     * Увеличение количества съеденной еды
     */
    public void plusFoodEaten() {
        foodEaten++;
    }

    /**
     * Увеличение количества выпитых эликсиров
     */
    public void plusPotionConsumed() {
        potionsConsumed++;
    }

    /**
     * Увеличение количества прочитанных свитков
     */
    public void plusReadScrolls() {
        readScrolls++;
    }

    /**
     * Увеличение количества успешных атак
     */
    public void plusSuccessHits() {
        successHits++;
    }

    /**
     * Увеличение количества пропущенных ударов
     */
    public void plusHitsMissed() {
        hitsMissed++;
    }

    /**
     * Увеличение количества пройденных шагов
     */
    public void plusStepsTaken() {
        stepsTaken++;
    }

    @Override
    public String toString() {
        return "Персонаж: " + name + "\n" +
                "Собрано сокровищ: " + gold + "\n" +
                "Достигнутый уровень: " + levelAchieved + "\n" +
                "Побеждено врагов: " + enemiesDefeated + "\n" +
                "Съедено еды: " + foodEaten + "\n" +
                "Выпито эликсиров: " + potionsConsumed + "\n" +
                "Прочитано свитков: " + readScrolls + "\n" +
                "Успешных атак: " + successHits + "\n" +
                "Пропущенных ударов: " + hitsMissed + "\n" +
                "Пройдено шагов: " + stepsTaken;
    }

    public JSONArray toJson(){
        var statisticsData = new JSONArray();
        var stats = new JSONObject();
        stats.put("name", name);
        stats.put("gold", gold);
        stats.put("level", levelAchieved);
        stats.put("enemies_defeated", enemiesDefeated);
        stats.put("food_eaten", foodEaten);
        stats.put("potions_consumed", potionsConsumed);
        stats.put("read_scrolls", readScrolls);
        stats.put("success_hits", successHits);
        stats.put("hits_missed", hitsMissed);
        stats.put("steps_taken", stepsTaken);
        statisticsData.add(stats);
        return statisticsData;
    }
    public static Statistics fromJson(JSONObject statsJson) {
        Statistics stats;
        stats = new Statistics((String) statsJson.get("name"));
        stats.gold = ((Long) statsJson.get("gold")).intValue();
        stats.successHits = ((Long) statsJson.get("success_hits")).intValue();
        stats.enemiesDefeated = ((Long) statsJson.get("enemies_defeated")).intValue();
        stats.levelAchieved = ((Long) statsJson.get("level")).intValue();
        stats.hitsMissed = ((Long) statsJson.get("hits_missed")).intValue();
        stats.readScrolls = ((Long) statsJson.get("read_scrolls")).intValue();
        stats.foodEaten = ((Long) statsJson.get("food_eaten")).intValue();
        stats.potionsConsumed = ((Long) statsJson.get("potions_consumed")).intValue();
        stats.stepsTaken = ((Long) statsJson.get("steps_taken")).intValue();
        return stats;
    }

    public void setGold(int gold) {
        this.gold = gold;
    }

    public void setEnemiesDefeated(int enemiesDefeated) {
        this.enemiesDefeated = enemiesDefeated;
    }

    public void setFoodEaten(int foodEaten) {
        this.foodEaten = foodEaten;
    }

    public void setHitsMissed(int hitsMissed) {
        this.hitsMissed = hitsMissed;
    }

    public void setLevelAchieved(int levelAchieved) {
        this.levelAchieved = levelAchieved;
    }

    public void setPotionsConsumed(int potionsConsumed) {
        this.potionsConsumed = potionsConsumed;
    }

    public void setReadScrolls(int readScrolls) {
        this.readScrolls = readScrolls;
    }

    public void setStepsTaken(int stepsTaken) {
        this.stepsTaken = stepsTaken;
    }

    public void setSuccessHits(int successHits) {
        this.successHits = successHits;
    }

    public String getName() {
        return name;
    }

    public int getGold() {
        return gold;
    }

    public int getLevelAchieved() {
        return levelAchieved;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public int getFoodEaten() {
        return foodEaten;
    }

    public int getPotionsConsumed() {
        return potionsConsumed;
    }

    public int getReadScrolls() {
        return readScrolls;
    }

    public int getSuccessHits() {
        return successHits;
    }

    public int getHitsMissed() {
        return hitsMissed;
    }

    public int getStepsTaken() {
        return stepsTaken;
    }

}
