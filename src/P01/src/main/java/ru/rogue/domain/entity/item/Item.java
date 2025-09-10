package ru.rogue.domain.entity.item;

import org.json.simple.JSONObject;
import ru.rogue.domain.dungeon.FieldType;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.Entity;
import ru.rogue.domain.Cords;

import java.util.ArrayList;
import java.util.Random;

/**
 * Полезные предметы случайным образом разбросаны по уровню
 */
public abstract class Item extends Entity {

    /**
     * Тип предмета (еда, эликсир, свиток, оружие)
     */
    private ItemType type;

    public ItemType getType() {
        return type;
    }

    /**
     * Размещение предмета на любой свободной клетке поля
     *
     * @param level Указатель на текущий уровень
     */
    @Override
    public void spawn(Level level) {
        ArrayList<Cords> freeCords = level.getFreeCords();  // получаем массив свободных координат
        Random rnd = new Random();
        Cords spawnCords = freeCords.get(rnd.nextInt(freeCords.size()));  // выбираем случайные координаты
        this.setX(spawnCords.x);  // назначаем координаты предмета
        this.setY(spawnCords.y);
        level.setFieldElement(this.x, this.y, FieldType.ITEM);  // ставим маркер предмета на карту
    }

    public abstract JSONObject toJSON();

    public abstract Item fromJSON(JSONObject obj);

}
