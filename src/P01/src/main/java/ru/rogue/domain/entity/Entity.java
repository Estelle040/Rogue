package ru.rogue.domain.entity;

import ru.rogue.domain.dungeon.FieldType;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.item.weapon.Weapon;

/** Сущность описывает любой объект на карте уровня */
abstract public class Entity {

    /** Координата по ОХ */
    protected int x;
    /** Координата по ОУ */
    protected int y;

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    /**
     * Генерация сущности на карте
     *
     * @param level Указатель на текущий уровень
     */
    abstract public void spawn(Level level);

    /**
     * Исчезновение с карты
     *
     * @param level Указатель на текущий уровень
     */
    public void dissapearing(Level level) {
        level.setFieldElement(x, y, FieldType.FREE);  // клетка освобождается
        x = -1;  // координаты уводятся с поля
        y = -1;
        if (!(this instanceof Weapon)) {
            level.getEntities().remove(this);  // удаление их массива сущностей уровня
        }
    }

}
