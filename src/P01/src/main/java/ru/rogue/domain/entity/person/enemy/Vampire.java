package ru.rogue.domain.entity.person.enemy;

import ru.rogue.domain.Cords;

/** Вампир: высокая ловкость, враждебность и здоровье; низкая сила */
public class Vampire extends Enemy {

    /** Первый удар по вампиру (да/нет) */
    private boolean isFirstHit;

    public Vampire() {
        super(32, 32, 20, 8, 5, 64);
        isFirstHit = true;
    }

    /**
     * Паттерн движения вампира.
     * Ходит на одну клетку (по прямой или по диагонали)
     */
    @Override
    public void movingPattern() {
        nextCords.clear();
        nextCords.add(new Cords(x + 1, y + 1));
        nextCords.add(new Cords(x + 1, y - 1));
        nextCords.add(new Cords(x - 1, y + 1));
        nextCords.add(new Cords(x - 1, y - 1));
        nextCords.add(new Cords(x + 1, y));
        nextCords.add(new Cords(x - 1, y));
        nextCords.add(new Cords(x, y + 1));
        nextCords.add(new Cords(x, y - 1));
    }

    /**
     * Получение урона вампиром
     *
     * @param damage Количество единиц урона
     * Первый удар по вампиру - всегда промах
     */
    @Override
    public void takingDamage(int damage) {
        if (!isFirstHit) {
            health -= damage;
        } else {
            isFirstHit = false;
        }
    }

    @Override
    public String toString() {
        return "Вампир (" + health + "/" + maxHealth + " HP)";
    }

}
