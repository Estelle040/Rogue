package ru.rogue.domain.entity.item;

import ru.rogue.domain.dungeon.FieldType;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.Entity;
import ru.rogue.domain.Cords;

import java.util.ArrayList;
import java.util.Random;

/** Сокровища генерируются в комнатах на уровне */
public class Treasure extends Entity {

    /** Стоимость сокровища */
    private final int value;

    /**
     * Конструктор сокровища
     * @param levelIndex Номер уровня
     * Стоимость сокровищ повышается с уровнем подземелья
     */
    public Treasure(int levelIndex) {
        Random rnd = new Random();
        value = 10 * levelIndex + rnd.nextInt(levelIndex) * 5;
    }

    public int getValue() {
        return value;
    }

    /**
     * Размещение сокровища на любой свободной клетке поля
     *
     * @param level Указатель на текущий уровень
     */
    @Override
    public void spawn(Level level) {
        ArrayList<Cords> freeCords = level.getFreeCords();  // получаем массив свободных координат
        Random rnd = new Random();
        Cords spawnCords = freeCords.get(rnd.nextInt(freeCords.size()));  // выбираем случайные координаты
        this.setX(spawnCords.x);  // назначаем координаты сокровища
        this.setY(spawnCords.y);
        level.setFieldElement(this.x, this.y, FieldType.TREASURE);  // ставим маркер сокровища на карту
    }

    @Override
    public String toString() {
        return "Сокровище (" + value + " золотых)";
    }

}
