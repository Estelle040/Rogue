package ru.rogue.domain.entity.item.potion;

import org.json.simple.JSONObject;
import ru.rogue.domain.entity.item.Item;
import ru.rogue.domain.entity.item.food.Food;
import ru.rogue.domain.entity.item.food.FoodType;

/**
 * Эликсир временно повышает одну из характеристик (макс здоровье, силу или ловкость)
 */
public class Potion extends Item {

    /**
     * Тип эликсира
     */
    private PotionType type;
    /**
     * Количество ходов до снятия эффекта эликсира
     */
    private int stepsLeft;
    /**
     * Единицы увеличения максимального здоровья
     */
    private int maxHealth;
    /**
     * Единицы увеличения ловкости
     */
    private int dexterity;
    /**
     * Единицы увеличения силы
     */
    private int strength;

    public Potion() {
        type = null;
        stepsLeft = 800;
        maxHealth = 0;
        dexterity = 0;
        strength = 0;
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

    public int getStepsLeft() {
        return stepsLeft;
    }

    /**
     * Преобразовывает объект эликсира в рандомный тип
     *
     * @param rnd Случайное число
     * @return Эликсир случайного типа
     */
    public Potion randomPotion(int rnd) {
        rnd = rnd % 3;

        switch (rnd) {
            case 0:
                type = PotionType.HEALTH;
                maxHealth = 4;
                break;
            case 1:
                type = PotionType.DEXTERITY;
                dexterity = 2;
                break;
            case 2:
                type = PotionType.STRENGTH;
                strength = 2;
                break;
        }

        return this;
    }

    /**
     * Уменьшает количество ходов до снятия эффекта эликсира на один
     */
    public void fewerStepsLeft() {
        stepsLeft--;
    }

    @Override
    public String toString() {
        if (type != null) {
            return switch (type) {
                case HEALTH -> "Эликсир Здоровья (+4 макс. здоровья на 800 шагов)";
                case STRENGTH -> "Эликсир Силы (+2 на 800 шагов)";
                case DEXTERITY -> "Эликсир Ловкости (+2 на 800 шагов)";
            };
        } else {
            return "potion";
        }
    }

    @Override
    public JSONObject toJSON() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("item_type", "potion");
        jsonObject.put("type", type.toString());
        jsonObject.put("strength", strength);
        jsonObject.put("max_health", maxHealth);
        jsonObject.put("dexterity", dexterity);
        jsonObject.put("steps_left", stepsLeft);
        return jsonObject;
    }

    @Override
    public Item fromJSON(JSONObject obj) {
        PotionType type = PotionType.valueOf((String) obj.get("type"));
        int maxHealth = ((Long) obj.get("max_health")).intValue();
        int strength = ((Long) obj.get("strength")).intValue();
        int stepsleft = ((Long) obj.get("steps_left")).intValue();
        int dexterity = ((Long) obj.get("dexterity")).intValue();
        Potion potion = new Potion();
        potion.strength = strength;
        potion.stepsLeft = stepsleft;
        potion.maxHealth = maxHealth;
        potion.dexterity = dexterity;
        potion.type = type;
        return potion;
    }
}
