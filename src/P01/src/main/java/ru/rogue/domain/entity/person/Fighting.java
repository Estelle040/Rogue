package ru.rogue.domain.entity.person;

import ru.rogue.domain.dungeon.Level;

/** Интерфейс сражения */
public interface Fighting {

    /**
     * Проверка успешности атаки
     *
     * @param person Объект атаки
     * @return true, если атака успешная; false, если атака провалилась
     */
    boolean isHit(Person person);

    /**
     * Атака
     *
     * @param level     Указатель на текущий уровень
     * @param person    Объект атаки
     */
    void attacking(Level level, Person person);

    /**
     * Получение урона
     *
     * @param damage Количество единиц урона
     */
    void takingDamage(int damage);

}
