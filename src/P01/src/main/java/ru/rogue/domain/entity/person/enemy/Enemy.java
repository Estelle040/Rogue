package ru.rogue.domain.entity.person.enemy;

import ru.rogue.domain.Cords;
import ru.rogue.domain.dungeon.FieldType;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.entity.person.Person;
import ru.rogue.domain.entity.person.MainCharacter;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

import static java.lang.Math.abs;

/**
 * Противник перемещается по подземелью и при встрече с персонажем нападает на него
 */
public abstract class Enemy extends Person {

    /**
     * Показатель враждебности (расстояние, с которого противник начинает преследовать персонажа)
     */
    private final int hostility;  // враждебность (расстояние, с которого преследует игрока)
    /**
     * Тип клетки, на которую наступает противник (сохранение для следующего шага)
     */
    protected FieldType previousFieldType;
    /**
     * Список возможных ходов
     */
    protected ArrayList<Cords> nextCords;

    public Enemy(int health, int maxHealth, int dexterity,
                 int strength, int hostility, int reward) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.dexterity = dexterity;
        this.strength = strength;
        this.hostility = hostility;
        this.gold = reward;

        message = "";
        previousFieldType = FieldType.FREE;
        nextCords = new ArrayList<>();
    }

    /**
     * Размещение противника на случайной свободной клетке карты (кроме стартовой комнаты)
     *
     * @param level Указатель на текущий уровень
     */
    @Override
    public void spawn(Level level) {
        ArrayList<Cords> freeCords = level.getFreeCordsExceptStartRoom();  // получаем массив свободных координат
        Random rnd = new Random();
        Cords spawnCords = freeCords.get(rnd.nextInt(freeCords.size()));  // выбираем случайные координаты
        this.setX(spawnCords.x);  // назначаем координаты противника
        this.setY(spawnCords.y);
        level.setFieldElement(this.x, this.y, FieldType.ENEMY);  // ставим маркер противника на карту
    }

    /**
     * Атака
     *
     * @param level     Указатель на текущий уровень
     * @param character Объект атаки (персонаж)
     */
    @Override
    public void attacking(Level level, Person character) {
        if (isHit(character)) {
            character.takingDamage(strength);
            if (this instanceof Vampire) {  // вампир уменьшает максимальное здоровье персонажа
                ((MainCharacter) character).takingDamageFromVampire();
            }
            message = this + " проводит успешную атаку (" + strength + " ед. урона)";
        } else {
            message = this + " атаковал и промахнулся";
        }
    }

    /**
     * Абстрактный метод передвижения, который будет уникальным для каждого противника.
     * Заполняет список возможных ходов
     */
    abstract public void movingPattern();

    /**
     * Получение координат для хода противника
     *
     * @param character Персонаж
     * @param level     Указатель на текущий уровень
     * @return Случайные координаты из списка возможных
     */
    protected Cords getNextCords(Person character, Level level) {
        FieldType nextFieldElement;
        Iterator<Cords> cordsIterator = nextCords.iterator();

        while (cordsIterator.hasNext()) {  // проверка, чтобы противник не наступал на других противников и лестницу
            Cords cords = cordsIterator.next();
            nextFieldElement = level.getFieldElement(cords.x, cords.y);
            switch (nextFieldElement) {
                case ENEMY, STAIRS, BORDER, NON, DOOR, CORRIDOR:
                    cordsIterator.remove();
                    break;
                default:
                    if (character.getX() == cords.x && character.getY() == cords.y) {  // противник не наступает на игрока
                        cordsIterator.remove();
                    }
                    break;
            }

        }

        Random rnd = new Random();
        int randomCords = rnd.nextInt(nextCords.size());
        return nextCords.get(randomCords);
    }

    /**
     * Движение противника
     *
     * @param character Персонаж (для потенциальной атаки)
     * @param level     Указатель на текущий уровень
     */
    public void moving(Person character, Level level) {
        if (detectCharacter(character, level)) {
            movingToCharacter(character, level);
        } else {
            message = "";
            movingPattern();  // формируем список возможных ходов
            Cords next = getNextCords(character, level);  // выбираем случайные
            level.setFieldElement(x, y, previousFieldType);  // возвращаем клетке предыдущий тип
            previousFieldType = level.getFieldElement(next.x, next.y);  // запоминаем тип элемента на следующей клетке
            setX(next.x);  // меняем координаты противника
            setY(next.y);
            level.setFieldElement(x, y, FieldType.ENEMY);  // назначаем элемент под противника
        }
    }

    /**
     * Движение по направлению к игроку
     *
     * @param character Персонаж
     * @param level     Указатель на текущий уровень
     *                  Если на клетке следующего шага стоит персонаж, противник атакует его
     */
    protected void movingToCharacter(Person character, Level level) {
        message = "Вас заметил монстр";
        int enemyX = this.x;
        int enemyY = this.y;
        int characterX = character.getX();
        int characterY = character.getY();

        if (enemyX < characterX) {
            enemyX++;
        } else if (enemyX > characterX) {
            enemyX--;
        }
        if (enemyY < characterY) {
            enemyY++;
        } else if (enemyY > characterY) {
            enemyY--;
        }
        var nextFieldType = level.getFieldElement(enemyX, enemyY); //сохраняем следующую клетку

        // это не работало по диагонали, приводило к тому что противник мог войти в игрока
        // из за этого противник застревал в игроке и под игроком всегда было бы FieldType.ENEMY
        // if (abs(enemyX - characterX) + abs(enemyY - characterY) == 1) {  // if stands on character
        if (nextFieldType == FieldType.ENEMY // запрещаем идти "по головам"
                || nextFieldType == FieldType.DOOR // даем возможность спрятаться
                || nextFieldType == FieldType.CORRIDOR // даем возможность спрятаться
                || nextFieldType == FieldType.BORDER) // без этого враги могли просочиться сквозь стену
            return;
        if (enemyX == characterX && enemyY == characterY) {
            attacking(level, character);
        } else {
            level.setFieldElement(this.x, this.y, previousFieldType); // Очищаем старое место
            previousFieldType = nextFieldType; // Запоминаем, что было в новой клетке
            this.x = enemyX;  // moving forward
            this.y = enemyY;
            level.setFieldElement(this.x, this.y, FieldType.ENEMY); // Устанавливаем врага
        }

    }

    /**
     * Проверка, заметил ли противник персонажа
     *
     * @param character Персонаж
     * @param level     Указатель на текущий уровень
     *                  Если персонаж в радиусе враждебности противника и между ними нет стен, лестницы и других противников, персонаж замечен
     * @return Замечен ли персонаж (да/нет)
     */
    protected boolean detectCharacter(Person character, Level level) {
        boolean isDetected = true;
        int enemyX = this.x;
        int enemyY = this.y;
        int characterX = character.getX();
        int characterY = character.getY();

        if ((abs(characterX - enemyX) <= hostility) && (abs(characterY - enemyY) <= hostility)) {
            // character is in the detecting range
            while (enemyX != characterX || enemyY != characterY) { // Ставим ИЛИ так как цикл не выполнялся если Игрок и персонаж стояли только на одной линии
                if (enemyX < characterX) {
                    enemyX++;
                } else if (enemyX > characterX) {
                    enemyX--;
                }
                if (enemyY < characterY) {
                    enemyY++;
                } else if (enemyY > characterY) {
                    enemyY--;
                }
                if (level.getFieldElement(enemyX, enemyY) == FieldType.NON ||   // can't see through walls
                        level.getFieldElement(enemyX, enemyY) == FieldType.BORDER ||
                        level.getFieldElement(enemyX, enemyY) == FieldType.ENEMY ||   // can't see through other enemies
                        level.getFieldElement(enemyX, enemyY) == FieldType.STAIRS ||   // can't see through stairs
                        level.getFieldElement(enemyX, enemyY) == FieldType.DOOR) {    // can't see through doors
                    isDetected = false;
                    break;
                }
            }
        } else {
            isDetected = false;
        }
        return isDetected;
    }

}
