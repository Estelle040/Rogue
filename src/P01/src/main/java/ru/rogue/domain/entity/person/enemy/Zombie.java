package ru.rogue.domain.entity.person.enemy;

import ru.rogue.domain.Cords;

/** Зомби: низкая ловкость; средняя сила, враждебность; высокое здоровье. */
public class Zombie extends Enemy {

    public Zombie() {
        super(16, 16, 10, 10, 3, 10);
    }

    /**
     * Паттерн движения зомби.
     * Ходит на одну клетку в случайном направлении по прямой
     */
    @Override
    public void movingPattern() {
        nextCords.clear();
        nextCords.add(new Cords(x + 1, y));
        nextCords.add(new Cords(x - 1, y));
        nextCords.add(new Cords(x, y + 1));
        nextCords.add(new Cords(x, y - 1));
    }

    @Override
    public String toString() {
        return "Зомби (" + health + "/" + maxHealth + " HP)";
    }

}
