package ru.rogue.controller;

import com.googlecode.lanterna.TextColor;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.item.Item;
import ru.rogue.domain.entity.item.food.Food;
import ru.rogue.domain.entity.item.potion.Potion;
import ru.rogue.domain.entity.item.scroll.Scroll;
import ru.rogue.domain.entity.item.weapon.Weapon;
import ru.rogue.domain.entity.person.enemy.*;

import static com.googlecode.lanterna.TextColor.ANSI.*;

/** Класс-переводчик модели игрового поля в представление для фронта */
public class FieldView {

    /** Высота поля */
    private final int VIEW_HEIGHT;
    /** Ширина поля */
    private final int VIEW_WIDTH;
    /** Двумерный массив с символами для отображения */
    private final String[][] symbols;
    /** Двумерный массив с цветами для окраски символов */
    private final TextColor.ANSI[][] colors;
    /** Уровень с информацией из модели */
    private final Level level;

    public FieldView(Level level) {
        VIEW_HEIGHT = level.getHEIGHT();
        VIEW_WIDTH = level.getWIDTH();
        this.level = level;
        symbols = new String[VIEW_HEIGHT][VIEW_WIDTH];
        colors = new TextColor.ANSI[VIEW_HEIGHT][VIEW_WIDTH];
    }

    public TextColor.ANSI[][] getColors() {
        return colors;
    }

    /**
     * Перевод модели в представление
     * @return Двумерный массив итоговых символов
     */
    public String[][] domainMapToView() {
        for (int i = 0; i < VIEW_HEIGHT; i++) {
            for (int j = 0; j < VIEW_WIDTH; j++) {
                switch (level.getMap()[i][j]) {
                    case NON:
                        symbols[i][j] = " ";
                        colors[i][j] = WHITE;
                        break;
                    case TREASURE:
                        symbols[i][j] = "$";
                        colors[i][j] = YELLOW_BRIGHT;
                        break;
                    case STAIRS:
                        symbols[i][j] = "E";
                        colors[i][j] = WHITE;
                        break;
                    case CORRIDOR:
                        symbols[i][j] = ",";
                        colors[i][j] = WHITE;
                        break;
                    case BORDER:
                        symbols[i][j] = "#";
                        colors[i][j] = WHITE;
                        break;
                    case DOOR:
                        symbols[i][j] = "D";
                        colors[i][j] = WHITE;
                        break;
                    case FREE:
                        symbols[i][j] = ".";
                        colors[i][j] = BLACK_BRIGHT;
                        break;
                    case ITEM:
                        symbols[i][j] = findItemType(i, j);
                        colors[i][j] = WHITE;
                        break;
                    case ENEMY:
                        symbols[i][j] = findEnemyType(i, j);
                        break;
                }
            }
        }
        return symbols;
    }

    /**
     * Отрисовка предметов
     * @param i Индекс сущности (строка)
     * @param j Индекс сущности (столбец)
     * @return Символ для отображения сущности
     */
    private String findItemType(int i, int j) {
        Item item = (Item) level.getEntityByIndex(j, i);
        String symbol = "";
        if (item instanceof Food) {
            symbol = "f";
        } else if (item instanceof Potion) {
            symbol = "?";
        } else if (item instanceof Scroll) {
            symbol = "/";
        } else if (item instanceof Weapon) {
            symbol = "!";
        }
        return symbol;
    }

    /**
     * Отрисовка противников
     * @param i Индекс сущности (строка)
     * @param j Индекс сущности (столбец)
     * @return Символ для отображения сущности
     */
    private String findEnemyType(int i, int j) {
        Enemy enemy = (Enemy) level.getEntityByIndex(j, i);
        String symbol = "";
        if (enemy instanceof Ghost) {
            if (((Ghost) enemy).isVisible()) {
                symbol = "g";
                colors[i][j] = WHITE_BRIGHT;
            } else {
                symbol = ".";
                colors[i][j] = BLACK_BRIGHT;
            }
        } else if (enemy instanceof Snake) {
            symbol = "s";
            colors[i][j] = WHITE_BRIGHT;
        } else if (enemy instanceof Zombie) {
            symbol = "z";
            colors[i][j] = GREEN;
        } else if (enemy instanceof Ogre) {
            symbol = "O";
            colors[i][j] = YELLOW;
        } else if (enemy instanceof Vampire) {
            symbol = "v";
            colors[i][j] = RED;
        }
        return symbol;
    }

}
