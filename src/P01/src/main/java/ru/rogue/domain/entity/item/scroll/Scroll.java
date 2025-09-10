package ru.rogue.domain.entity.item.scroll;

import org.json.simple.JSONObject;
import ru.rogue.domain.entity.item.Item;
import ru.rogue.domain.entity.item.potion.Potion;
import ru.rogue.domain.entity.item.potion.PotionType;

/**
 * Свиток постоянно повышает одну из характеристик (макс здоровье, силу или ловкость)
 */
public class Scroll extends Item {

    /**
     * Тип свитка
     */
    private ScrollType type;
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

    public Scroll() {
        type = null;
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

    /**
     * Преобразование свитка к случайному типу
     *
     * @param rnd Случайное число
     * @return Свиток случайного типа
     */
    public Scroll randomScroll(int rnd) {
        rnd = rnd % 3;

        switch (rnd) {
            case 0:
                type = ScrollType.HEALTH;
                maxHealth = 1;
                break;
            case 1:
                type = ScrollType.DEXTERITY;
                dexterity = 1;
                break;
            case 2:
                type = ScrollType.STRENGTH;
                strength = 1;
                break;
        }

        return this;
    }

    @Override
    public String toString() {
        if (type != null) {
            return switch (type) {
                case HEALTH -> "Свиток Здоровья (+1 к макс. здоровью)";
                case STRENGTH -> "Свиток Силы (+1 к силе)";
                case DEXTERITY -> "Свиток Ловкости (+1 к ловкости)";
            };
        } else {
            return "scroll";
        }
    }

    @Override
    public JSONObject toJSON() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("item_type", "scroll");
        jsonObject.put("type", type.toString());
        jsonObject.put("strength", strength);
        jsonObject.put("max_health", maxHealth);
        jsonObject.put("dexterity", dexterity);
        return jsonObject;
    }

    @Override
    public Item fromJSON(JSONObject obj) {
        ScrollType type = ScrollType.valueOf((String) obj.get("type"));
        int maxHealth = ((Long) obj.get("max_health")).intValue();
        int strength = ((Long) obj.get("strength")).intValue();
        int dexterity = ((Long) obj.get("dexterity")).intValue();
        Scroll scroll = new Scroll();
        scroll.strength = strength;
        scroll.maxHealth = maxHealth;
        scroll.dexterity = dexterity;
        scroll.type = type;
        return scroll;
    }
}
