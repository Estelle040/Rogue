package ru.rogue.domain.entity.person.enemy;

import ru.rogue.domain.Cords;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.person.Person;

/** Огр: высокая сила и здоровье, средняя враждебность, низкая ловкость */
public class Ogre extends Enemy {

    /** Отдыхает после атаки (да/нет) */
    private boolean chilling;

    public Ogre() {
        super(32, 32, 10, 16, 3, 56);
        chilling = false;
    }

    /**
     * Атака
     *
     * @param level     Указатель на текущий уровень
     * @param character Объект атаки (персонаж)
     * После каждой атаки огр отдыхает один ход, затем гарантированно контратакует
     */
    @Override
    public void attacking(Level level, Person character) {
        if (!chilling) {
            if (isHit(character)) {
                character.takingDamage(strength);
                message = this + " проводит успешную атаку (" + strength + " ед. урона)";
            } else {
                message = this + " атаковал и промахнулся";
            }
            chilling = true;
        } else {
            message = this + " отдыхает после атаки";
            chilling = false;
        }
    }

    /**
     * Паттерн движения орка.
     * Ходит на две клетки в случайном направлении
     */
    @Override
    public void movingPattern() {
        nextCords.clear();
        nextCords.add(new Cords(x + 2, y));
        nextCords.add(new Cords(x - 2, y));
        nextCords.add(new Cords(x, y + 2));
        nextCords.add(new Cords(x, y - 2));
    }

    @Override
    public String toString() {
        return "Огр (" + health + "/" + maxHealth + " HP)";
    }

}
