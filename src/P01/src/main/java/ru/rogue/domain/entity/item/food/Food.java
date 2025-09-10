package ru.rogue.domain.entity.item.food;

import org.json.simple.JSONObject;
import ru.rogue.domain.entity.item.Item;

/**
 * Еда повышает текущее здоровье
 */
public class Food extends Item {

    /**
     * Тип еды
     */
    private FoodType type;
    /**
     * Количество восстанавливаемого текущего здоровья
     */
    private int health;

    public Food() {
        type = null;
        health = 0;
    }

    public int getHealth() {
        return health;
    }

    /**
     * Преобразовывает объект еды в рандомный тип
     *
     * @param rnd Случайное число
     * @return Еда случайного типа
     */
    public Food randomFood(int rnd) {
        rnd = rnd % 4;

        switch (rnd) {
            case 0:
                type = FoodType.SAUSAGE;
                health = 22;
                break;
            case 1:
                type = FoodType.CHEESE;
                health = 16;
                break;
            case 2:
                type = FoodType.COOKIE;
                health = 8;
                break;
            case 3:
                type = FoodType.APPLE;
                health = 4;
                break;
        }

        return this;
    }

    @Override
    public String toString() {
        if (type != null) {
            return switch (type) {
                case SAUSAGE -> "Колбаса (+22 к здоровью)";
                case CHEESE -> "Сыр (+16 к здоровью)";
                case COOKIE -> "Печенье (+8 к здоровью)";
                case APPLE -> "Яблоко (+4 к здоровью)";
            };
        } else {
            return "food";
        }
    }

    @Override
    public JSONObject toJSON() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("item_type", "food");
        jsonObject.put("type", type.toString());
        jsonObject.put("health", health);
        return jsonObject;
    }

    @Override
    public Item fromJSON(JSONObject obj) {
        FoodType type = FoodType.valueOf((String) obj.get("type"));
        int health = ((Long) obj.get("health")).intValue();
        Food food = new Food();
        food.health = health;
        food.type = type;
        return food;
    }
}
