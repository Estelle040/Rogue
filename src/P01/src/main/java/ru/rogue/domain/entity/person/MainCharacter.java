package ru.rogue.domain.entity.person;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import ru.rogue.controller.UserAction;
import ru.rogue.domain.dungeon.FieldType;
import ru.rogue.domain.dungeon.Level;
import ru.rogue.domain.dungeon.Room;
import ru.rogue.domain.entity.item.Item;
import ru.rogue.domain.entity.item.ItemType;
import ru.rogue.domain.entity.item.Treasure;
import ru.rogue.domain.entity.item.scroll.Scroll;
import ru.rogue.domain.entity.item.food.Food;
import ru.rogue.domain.entity.item.potion.Potion;
import ru.rogue.domain.entity.item.weapon.Weapon;
import ru.rogue.domain.Cords;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;


/**
 * Персонаж управляется игроком, перемещается по карте, взаимодействует с предметами и противниками
 */
public class MainCharacter extends Person {

    /**
     * Имя персонажа, которое будет записано в сохранении и в статистике
     */
    private final String name;
    /**
     * Оружие, используемое персонажем в данный момент (увеличивает силу)
     */
    private Weapon weapon;
    /**
     * Список действующих эффектов от эликсиров
     */
    private final ArrayList<Potion> effects;
    /**
     * Рюкзак-инвентарь, хранит до 9 предметов каждого типа
     */
    public Backpack backpack;
    /**
     * Статистика прохождения
     */
    private Statistics statistics;

    /**
     * Базовый конструктор, для новой игры
     *
     * @param name Имя игрока
     *             Полям класса Character присваиваются стартовые значения по умолчанию.
     *             Создаются новые объекты-слоты: рюкзак, оружие, действующие эффекты от эликсиров.
     *             Заводится новая статистика прохождения
     */
    public MainCharacter(String name) {  // start
        this.name = name;
        this.maxHealth = 32;
        this.health = 32;
        this.dexterity = 12;
        this.strength = 16;
        this.gold = 0;
        this.backpack = new Backpack();
        this.weapon = null;
        this.effects = new ArrayList<>();
        this.statistics = new Statistics(name);
        this.message = "";
    }

    public JSONArray toJson() {
        var playerData = new JSONArray();
        var playerJSONObj = new JSONObject();
        playerJSONObj.put("name", name);
        playerJSONObj.put("gold", gold);
        playerJSONObj.put("health", health);
        playerJSONObj.put("max_health", maxHealth);
        playerJSONObj.put("dexterity", dexterity);
        playerJSONObj.put("strength", strength);
        playerJSONObj.put("backpack", backpack.toJSON());
        if (this.weapon != null)
            playerJSONObj.put("weapon", weapon.toJSON());
        playerJSONObj.put("statistics", statistics.toJson());
        playerData.add(playerJSONObj);
        return playerData;
    }

    public static MainCharacter fromJson(JSONObject playerJson) {
        String name = (String) playerJson.get("name");
        MainCharacter player = new MainCharacter(name);

        player.gold = ((Long) playerJson.get("gold")).intValue();
        player.dexterity = ((Long) playerJson.get("dexterity")).intValue();
        player.strength = ((Long) playerJson.get("strength")).intValue();
        player.maxHealth = ((Long) playerJson.get("max_health")).intValue();
        player.health = ((Long) playerJson.get("health")).intValue();

        if (playerJson.containsKey("statistics")) {
            JSONArray statsArray = (JSONArray) playerJson.get("statistics");
            if (!statsArray.isEmpty()) {
                player.statistics = Statistics.fromJson((JSONObject) statsArray.get(0));
            }
        }
        if (playerJson.containsKey("backpack")) {
            JSONArray backpackArray = (JSONArray) playerJson.get("backpack");
            if (!backpackArray.isEmpty()) {
                player.backpack = Backpack.fromJSON(backpackArray);
            }
        }
        if (playerJson.containsKey("weapon")) {
            JSONObject object = (JSONObject) playerJson.get("weapon");
            Weapon wpn = new Weapon();
            player.weapon = (Weapon) wpn.fromJSON(object);
        }
        return player;
    }

    public void loadStatistic(Statistics statistics) {
        this.statistics = statistics;
    }

    /**
     * Параметризованный конструктор, для загрузки сохранения
     *
     * @param name       Имя персонажа
     * @param health     Текущее здоровье
     * @param maxHealth  Максимальное здоровье
     * @param strength   Сила
     * @param dexterity  Ловкость
     * @param gold       Золото
     * @param backpack   Рюкзак (инвентарь)
     * @param weapon     Оружие (дополнительные очки силы в бою)
     * @param effects    Список действующих эффектов от эликсиров
     * @param statistics Статистика прохождения
     */
    public MainCharacter(String name, int maxHealth, int health, int dexterity,
                         int strength, int gold, Backpack backpack, Weapon weapon,
                         ArrayList<Potion> effects, Statistics statistics) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = health;
        this.dexterity = dexterity;
        this.strength = strength;
        this.gold = gold;
        this.backpack = backpack;
        this.weapon = weapon;
        this.effects = effects;
        this.statistics = statistics;
        this.message = "";
    }

    public String getName() {
        return name;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    /**
     * Размещение игрока на уровне в стартовой комнате
     *
     * @param level Указатель на текущий уровень
     */
    @Override
    public void spawn(Level level) {
        Room startRoom = level.getRooms().stream()
                .filter(Room::isStart)
                .findFirst().orElse(null);  // получаем стартовую комнату
        if (startRoom != null) {
            Random rnd = new Random();
            Cords spawnCords;
            do {
                spawnCords = startRoom.getCords().get(rnd.nextInt(startRoom.getCords().size()));  // выбираем рандомные координаты
            } while (level.getFieldElement(spawnCords.x, spawnCords.y) != FieldType.FREE);  // клетка поля должна быть свободна
            this.setX(spawnCords.x);  // перемещение игрока
            this.setY(spawnCords.y);
        }
    }

    /**
     * Открывает рюкзак для просмотра предметов
     *
     * @param userAction Тип предмета, который хочет применить игрок
     * @return Лист предметов для выбора (может быть пустым)
     */
    public ArrayList<Item> openBackpack(UserAction userAction) {
        ArrayList<Item> itemList = new ArrayList<>();
        switch (userAction) {
            case TAKE_WEAPON:
                itemList = backpack.getItemList(ItemType.WEAPON);
                break;
            case EAT_FOOD:
                itemList = backpack.getItemList(ItemType.FOOD);
                break;
            case DRINK_POTION:
                itemList = backpack.getItemList(ItemType.POTION);
                break;
            case READ_SCROLL:
                itemList = backpack.getItemList(ItemType.SCROLL);
                break;
            default:
                break;
        }
        return itemList;
    }

    /**
     * Движение игрока по карте
     *
     * @param level      Указатель на текущий уровень
     * @param userAction Направление движения, переданное через контроллер
     *                   - При движении в сторону противника инициируется атака.
     *                   - При движении на клетку с предметом предмет отправляется в рюкзак, если тот не полон.
     *                   - При движении на клетку с сокровищем, оно добавляется к золоту игрока и исчезает с карты.
     *                   - При движении на клетку без противника изменяются координаты игрока, обновляется статистика.
     *                   - Если движение направлено на клетку вне комнат и коридоров, координаты игрока не меняются.
     */
    public void moving(Level level, UserAction userAction) throws IOException, ParseException {
        int nextX = this.x;
        int nextY = this.y;

        switch (userAction) {
            case UP:
                nextY--;
                break;
            case DOWN:
                nextY++;
                break;
            case LEFT:
                nextX--;
                break;
            case RIGHT:
                nextX++;
                break;
        }

        switch (level.getFieldElement(nextX, nextY)) {
            case ENEMY:
                Person enemy = (Person) level.getEntityByIndex(nextX, nextY);
                if (enemy != null) {
                    attacking(level, enemy);
                }
                break;
            case ITEM:
                pickUpItem(level, (Item) level.getEntityByIndex(nextX, nextY));
                this.x = nextX;
                this.y = nextY;
                potionTimePassing();
                statistics.plusStepsTaken();  // обновление статистики
                break;
            case TREASURE:
                pickUpTreasure(level, (Treasure) level.getEntityByIndex(nextX, nextY));
                this.x = nextX;
                this.y = nextY;
                potionTimePassing();
                statistics.plusStepsTaken();  // обновление статистики
                break;
            case STAIRS:
                message = "";
                teleport(level);
                break;
            case FREE, DOOR, CORRIDOR:
                FieldType previous = level.getFieldElement(x, y);

                if (level.getFieldElement(nextX, nextY) == FieldType.CORRIDOR) {
                    if (previous == FieldType.DOOR) {  // уходим из комнаты
                        level.setRoomVisibility(level.findRoomByDoor(x, y), false);
                    }
                    level.makeCorridorVisible(nextX, nextY);
                }

                if (level.getFieldElement(nextX, nextY) == FieldType.DOOR) {
                    if (previous == FieldType.CORRIDOR) {  // заходим в комнату
                        level.setRoomVisibility(level.findRoomByDoor(nextX, nextY), true);
                        level.makeBordersVisible(level.findRoomByDoor(nextX, nextY));
                    } else {
                        level.makeCorridorVisible(nextX, nextY);
                    }
                }

                this.x = nextX;
                this.y = nextY;
                potionTimePassing();
                statistics.plusStepsTaken();  // обновление статистики

                if (level.getFieldElement(nextX, nextY) == FieldType.CORRIDOR ||
                        level.getFieldElement(nextX, nextY) == FieldType.DOOR) {
                    level.makeCorridorVisible(x, y);
                }

                break;
            case NON, BORDER:
                break;
        }
    }

    /**
     * Телепорт на следующий уровень
     *
     * @param level Указатель на уровень для изменения
     */
    public void teleport(Level level) throws IOException, ParseException {
        statistics.plusLevelAchieved();  // обновление статистики
        level.next();  // обновление уровня
        spawn(level);  // перемещение персонажа на новый уровень
    }

    /**
     * Атака противника
     *
     * @param level Указатель на текущий уровень
     * @param enemy Противник
     *              При успешной атаке, противник теряет здоровье на величину силы персонажа + силы его оружия.
     */
    @Override
    public void attacking(Level level, Person enemy) {
        if (isHit(enemy)) {  // если попали
            enemy.takingDamage(strength);  // противник получает урон
            statistics.plusSuccessHits();  // обновление статистики
            if (weapon != null) {
                enemy.takingDamage(weapon.getStrength());  // доп урон оружием
                message = name + " атакует " + enemy + " и наносит " +
                        (strength + weapon.getStrength()) + " ед. урона";
            } else {
                message = name + " атакует " + enemy + " и наносит " +
                        strength + " ед. урона";
            }
            if (enemy.getHealth() <= 0) {  // если противник умер
                gold += enemy.getGold();  // получаем награду
                statistics.updateGold(this);  // обновление статистики
                statistics.plusEnemiesDefeated();
                enemy.dissapearing(level);  // убираем врага с карты
                message = name + " побеждает! (+" + enemy.getGold() + " золотых)";
            }
        } else {
            message = "Атака на " + enemy + " не удалась";
        }
    }

    /**
     * Получение урона
     *
     * @param damage Количество единиц урона
     *               Здоровье уменьшается на соответствующее количество урона
     */
    @Override
    public void takingDamage(int damage) {
        health -= damage;
        statistics.plusHitsMissed();
    }

    /**
     * Получение урона от вампира
     * Максимальное здоровье уменьшается на 1
     */
    public void takingDamageFromVampire() {
        maxHealth--;
        statistics.plusHitsMissed();
    }

    /**
     * Сбор сокровища
     *
     * @param level    Указатель на текущий уровень
     * @param treasure Сокровище
     *                 Стоимость сокровища прибавляется к золоту персонажа.
     *                 Обновляется статистика.
     *                 Сокровище исчезает с карты.
     */
    public void pickUpTreasure(Level level, Treasure treasure) {
        if (treasure != null) {
            gold += treasure.getValue();
            statistics.updateGold(this);
            treasure.dissapearing(level);
            message = "Найдено сокровище (+" + treasure.getValue() + " золотых)";
        }
    }

    /**
     * Сбор предметов
     *
     * @param level Указатель на текущий уровень
     * @param item  Предмет;
     *              Предмет отправляется в рюкзак, если тот не полон.
     *              Предмет исчезает с карты.
     */
    public void pickUpItem(Level level, Item item) {
        if (item != null) {
            if (backpack.putItem(item)) {
                item.dissapearing(level);
                message = "Получен предмет: " + item;
            } else {
                message = "Рюкзак полон";
            }
        } else {
            message = "something wrong with this item";
        }
    }

    /**
     * Использование предмета
     *
     * @param level Указатель на текущий уровень
     * @param item  Предмет
     *              Старое оружие выбрасывается на соседнюю клетку.
     */
    public void useItem(Level level, Item item) {
        message = "";
        if (item instanceof Food) {
            eating((Food) item);
        } else if (item instanceof Potion) {
            drinkingPotion((Potion) item);
        } else if (item instanceof Scroll) {
            readingScroll((Scroll) item);
        } else if (item instanceof Weapon) {
            if (throwingWeapon(level)) {
                this.weapon = (Weapon) item;
                message = "Новое оружие: " + weapon;
            } else {
                message = "Оружие можно выбросить только на свободную клетку комнаты";
            }
        }
        backpack.items.remove(item);
    }

    private void eating(Food food) {
        if (health + food.getHealth() < maxHealth) {
            health += food.getHealth();  // увеличение текущего здоровья
        } else {
            health = maxHealth;  // не выше максимального
        }
        statistics.plusFoodEaten();  // обновление статистики
        message = "Съедено: " + food;
    }

    private void drinkingPotion(Potion potion) {
        effects.add(potion);  // добавление действующего эффекта в список
        maxHealth += potion.getMaxHealth();
        strength += potion.getStrength();
        dexterity += potion.getDexterity();
        health += potion.getMaxHealth();
        statistics.plusPotionConsumed();  // обновление статистики
        message = "Выпито: " + potion;
    }

    private void potionTimePassing() {
        for (Potion effect : effects) {
            effect.fewerStepsLeft();
            if (effect.getStepsLeft() <= 0) {
                effects.remove(effect);
                break;
            }
        }
    }

    private void readingScroll(Scroll scroll) {
        maxHealth += scroll.getMaxHealth();
        strength += scroll.getStrength();
        dexterity += scroll.getDexterity();
        health += scroll.getMaxHealth();
        statistics.plusReadScrolls();  // обновление статистики
        message = "Прочитано: " + scroll;
    }

    private boolean throwingWeapon(Level level) {
        // оружие при смене падает на нижнюю клетку от персонажа
        // если она занята, производится поиск свободной клетки и оружие сбрасывается на нее
        // если все клетки вокруг персонажа заняты, возвращает false
        boolean isThrown = true;
        if (this.weapon != null) {
            if (level.getFieldElement(this.x, this.y + 1) == FieldType.FREE) {
                this.weapon.setX(this.x);
                this.weapon.setY(this.y + 1);
            } else if (level.getFieldElement(this.x, this.y - 1) == FieldType.FREE) {
                this.weapon.setX(this.x);
                this.weapon.setY(this.y - 1);
            } else if (level.getFieldElement(this.x + 1, this.y) == FieldType.FREE) {
                this.weapon.setX(this.x + 1);
                this.weapon.setY(this.y);
            } else if (level.getFieldElement(this.x - 1, this.y) == FieldType.FREE) {
                this.weapon.setX(this.x - 1);
                this.weapon.setY(this.y);
            } else {
                isThrown = false;
            }

            if (isThrown) {
                System.out.println(weapon + " x: " + weapon.getX() + " y: " + weapon.getY());
                level.setFieldElement(weapon.getX(), weapon.getY(), FieldType.ITEM);  // fill map
                level.getEntities().add(weapon);
            }
        }
        return isThrown;
    }

    @Override
    public String toString() {
        int weaponStrength = 0;
        if (weapon != null) {
            weaponStrength = weapon.getStrength();
        }
        return String.format("Здоровье:%3d /%3d    Сила:%3d (+ %d)    Ловкость:%3d    Золото: %d",
                health, maxHealth, strength, weaponStrength, dexterity, gold);
    }

}
