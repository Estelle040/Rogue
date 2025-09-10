package ru.rogue.domain;

import org.json.simple.parser.ParseException;
import ru.rogue.controller.UserAction;
import ru.rogue.domain.dungeon.FieldType;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.Entity;
import ru.rogue.domain.entity.item.Item;
import ru.rogue.domain.entity.person.enemy.Enemy;
import ru.rogue.domain.entity.person.MainCharacter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Игровая сессия
 */
public class GameSession {

    /**
     * Уровень
     */
    private Level level;
    /**
     * Персонаж
     */
    private MainCharacter character;

    private ArrayList<Item> itemList;
    /**
     * Сообщения о ходе игры
     */
    private ArrayList<String> messages;
    /**
     * Маркер продолжения игры
     */
    private boolean isGameRunning;

    public GameSession(String name) throws IOException, ParseException {
        level = new Level();
        messages = new ArrayList<>();
        character = new MainCharacter(name);  // имя через ввод
        itemList = new ArrayList<>();
        character.spawn(level);
        isGameRunning = true;
    }

    public void restartGame(String name) throws IOException, ParseException {
        level = new Level();
        messages = new ArrayList<>();
        character = new MainCharacter(name);  // имя через ввод
        itemList = new ArrayList<>();
        character.spawn(level);
        isGameRunning = true;
    }

    public void loadSession(MainCharacter character, int levelIdx) throws IOException, ParseException {
        level = new Level();
        level.setIndex(levelIdx);
        messages = new ArrayList<>();
        this.character = character;
        this.itemList = new ArrayList<>();
        character.spawn(level);
        isGameRunning = true;
    }

    public FieldType[][] getLevelField() {
        return level.getMap();
    }

    public int getCharacterHealth() {
        return character.getHealth();
    }

    public MainCharacter getCharacter() {
        return character;
    }

    public Level getLevel() {
        return level;
    }

    public ArrayList<String> getMessages() {
        return messages;
    }

    public boolean isGameRunning() {
        return isGameRunning;
    }

    public void switchGameStatus() {
        isGameRunning = !isGameRunning;
    }

    /**
     * Ход игрока (движение персонажа)
     *
     * @param action Направление движения
     */
    public void moveCharacter(UserAction action) throws IOException, ParseException {
        character.moving(level, action);
        messages.clear();
        messages.add(character.getMessage());  // сообщение об атаке или предметах
    }

    /**
     * Ход игрока (персонаж открывает рюкзак)
     *
     * @param action Какого типа предмет персонаж получает
     */
    public void openBackpack(UserAction action) {
        itemList = character.openBackpack(action);
        messages.clear();
        messages = character.backpack.itemListToMessage(itemList);
        // messages.add(character.getMessage());  // получаем список предметов
    }

    /**
     * Ход игрока (персонаж использует предмет)
     *
     * @param itemIndex Индекс предмета для использования
     */
    public void useItem(int itemIndex) {
        messages.clear();
        Item item;
        if (itemIndex > 0 && itemIndex <= itemList.size()) {
            item = character.backpack.getItem(itemList, itemIndex);  // получаем предмет
            if (item != null) {
                character.useItem(level, item);  // используем предмет
                messages.add(character.getMessage());  // сообщение об использовании предмета
            }
        }
        character.setMessage("");
        itemList.clear();
    }

    /**
     * Ход противников
     */
    public void enemyAction() {
        for (Entity enemy : level.getEntities()) {
            if (enemy instanceof Enemy) {
                ((Enemy) enemy).moving(character, level);
                if (!Objects.equals(((Enemy) enemy).getMessage(), "")) {
                    messages.add(((Enemy) enemy).getMessage());
                }
            }
        }
    }

    public boolean isGameWin() {
        if (level.getIndex() > 21) {
            isGameRunning = false;
            return true;
        }
        return false;
    }
}
