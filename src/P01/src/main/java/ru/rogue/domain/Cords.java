package ru.rogue.domain;

import java.util.Objects;

/** Координаты */
public class Cords {

    /** Координата по ОХ */
    public int x;
    /** Координата по ОУ */
    public int y;

    public Cords(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Переопределение для сравнения координат методом contains()
     * Для метода getFreeCordsExceptStartRoom() в классе уровня
     *
     * @param o Указатель на объект (координаты) для сравнения
     * @return true, если ЗНАЧЕНИЯ объектов одинаковы, иначе false
     */
    @Override
    public boolean equals(Object o) {
        if (o != null) {
            Cords otherCords = (Cords) o;
            return otherCords.x == this.x && otherCords.y == this.y;
        } else {
            return false;
        }
    }

    /**
     * Переопределяя equals(), обязательно также переопределить hashCode()
     *
     * @return hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

}
