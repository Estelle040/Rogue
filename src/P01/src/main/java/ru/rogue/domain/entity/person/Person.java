package ru.rogue.domain.entity.person;

import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.Entity;

import java.util.Random;

/**
 * Личность, базовый класс для Персонажа и Противника
 */
abstract public class Person extends Entity implements Fighting {

    /**
     * Текущее здоровье
     */
    protected int health;
    /**
     * Максимальное здоровье
     */
    protected int maxHealth;
    /**
     * Сила
     */
    protected int strength;
    /**
     * Ловкость
     */
    protected int dexterity;
    /**
     * Золото / вознаграждение
     */
    protected int gold;
    /**
     * Информация о действиях личности
     */
    protected String message;

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getStrength() {
        return strength;
    }

    public int getDexterity() {
        return dexterity;
    }

    public int getGold() {
        return gold;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Атака (абстрактный метод)
     *
     * @param level  Указатель на текущий уровень
     * @param person Объект атаки
     */
    abstract public void attacking(Level level, Person person);

    /**
     * Проверка успешности атаки
     *
     * @param person Объект атаки
     * @return true, если атака успешная; false, если атака провалилась
     */
    public boolean isHit(Person person) {
        Random rnd = new Random();
        int successChance = (int) ((double) this.dexterity / person.getDexterity() * 100);
        return rnd.nextInt(100) < successChance;
    }

    /**
     * Получение урона
     *
     * @param damage Количество единиц урона
     *               Здоровье уменьшается на соответствующее количество урона
     */
    public void takingDamage(int damage) {
        health -= damage;
    }

    public void setDexterity(int dexterity) {
        this.dexterity = dexterity;
    }

    public void setGold(int gold) {
        this.gold = gold;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

}
