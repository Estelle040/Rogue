package ru.rogue.domain.entity.item.weapon;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import ru.rogue.domain.entity.item.Item;
import ru.rogue.domain.entity.item.scroll.Scroll;
import ru.rogue.domain.entity.item.scroll.ScrollType;

/**
 * Оружие увеличивает силу персонажа, когда находится в руках
 */
public class Weapon extends Item {

    /**
     * Сила оружия
     */
    private int strength;
    /**
     * Тип оружия
     */
    private WeaponType type;

    public Weapon() {
        strength = 0;
        type = null;
    }

    public int getStrength() {
        return strength;
    }

    /**
     * Преобразование оружия к случайному типу
     *
     * @param rnd Случайное число
     * @return Свиток случайного типа
     */
    public Weapon randomWeapon(int rnd) {
        rnd = rnd % 5;

        switch (rnd) {
            case 0:
                type = WeaponType.TWO_HANDED_SWORD;
                strength = 6;
                break;
            case 1:
                type = WeaponType.SPEAR;
                strength = 5;
                break;
            case 2:
                type = WeaponType.LONG_SWORD;
                strength = 4;
                break;
            case 3:
                type = WeaponType.MACE;
                strength = 3;
                break;
            case 4:
                type = WeaponType.DAGGER;
                strength = 2;
                break;
        }

        return this;
    }

    @Override
    public String toString() {
        if (type != null) {
            return switch (type) {
                case TWO_HANDED_SWORD -> "Двуручный меч (+6 к силе)";
                case SPEAR -> "Копье (+5 к силе)";
                case LONG_SWORD -> "Длинный меч (+4 к силе)";
                case MACE -> "Булава (+3 к силе)";
                case DAGGER -> "Кинжал (+2 к силе)";
            };
        } else {
            return "weapon";
        }
    }

    @Override
    public JSONObject toJSON() {
        JSONObject jsonObject = new JSONObject();
        if (type != null) {
            jsonObject.put("item_type", "weapon");
            jsonObject.put("type", type.toString());
            jsonObject.put("strength", strength);
        }
        return jsonObject;
    }

    @Override
    public Item fromJSON(JSONObject obj) {
        String typeStr = (String) obj.get("type");
        if(typeStr == null) return new Weapon();
        WeaponType type = WeaponType.valueOf((String) obj.get("type"));
        int strength = ((Long) obj.get("strength")).intValue();
        Weapon weapon = new Weapon();
        weapon.strength = strength;
        weapon.type = type;
        return weapon;
    }
}
