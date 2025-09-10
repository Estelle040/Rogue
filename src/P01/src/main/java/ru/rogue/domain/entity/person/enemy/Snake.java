package ru.rogue.domain.entity.person.enemy;

import ru.rogue.domain.Cords;

/** Змей-маг: высокая ловкость и враждебность; низкая сила и здоровье */
public class Snake extends Enemy {

    public Snake() {
        super(12, 12, 32, 8, 5, 48);
    }

    /**
     * Паттерн движения змея-мага.
     * Ходит на одну клетку по диагонали в случайном направлении.
     */
    @Override
    public void movingPattern() {
        nextCords.clear();
        nextCords.add(new Cords(x + 1, y + 1));
        nextCords.add(new Cords(x + 1, y - 1));
        nextCords.add(new Cords(x - 1, y + 1));
        nextCords.add(new Cords(x - 1, y - 1));
    }

    @Override
    public String toString() {
        return "Змей-маг (" + health + "/" + maxHealth + " HP)";
    }

}
