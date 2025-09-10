package ru.rogue.domain.entity.person;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import ru.rogue.domain.entity.item.Item;
import ru.rogue.domain.entity.item.ItemType;
import ru.rogue.domain.entity.item.food.Food;
import ru.rogue.domain.entity.item.potion.Potion;
import ru.rogue.domain.entity.item.scroll.Scroll;
import ru.rogue.domain.entity.item.weapon.Weapon;

import java.util.ArrayList;

/**
 * Рюкзак - инвентарь игрока
 */
public class Backpack {

    /**
     * Список предметов в рюкзаке
     */
    protected ArrayList<Item> items;

    public Backpack() {
        items = new ArrayList<>();
    }

    public JSONArray toJSON() {
        JSONArray itemsArray = new JSONArray();
        for (Item item : items) {
                itemsArray.add(item.toJSON());
        }
        return itemsArray;
    }

    public static Backpack fromJSON(JSONArray backpackArray) {
        Backpack backpack = new Backpack();
        ArrayList<Item> loadItemsBackpack = new ArrayList<>();
        for (Object obj : backpackArray) {
            JSONObject itemJson = (JSONObject) obj;
            var type = (String) itemJson.get("item_type");
            Item item;
            switch (type){
                case "weapon":
                    item = new Weapon().fromJSON(itemJson);
                    loadItemsBackpack.add(item);
                    break;
                case "food":
                    item = new Food().fromJSON(itemJson);
                    loadItemsBackpack.add(item);
                    break;
                case "scroll":
                    item = new Scroll().fromJSON(itemJson);
                    loadItemsBackpack.add(item);
                    break;
                case "potion":
                    item = new Potion().fromJSON(itemJson);
                    loadItemsBackpack.add(item);
                    break;
            }
            backpack.items = loadItemsBackpack;
        }
        return backpack;
    }

    /**
     * Получение списка предметов определенного типа
     *
     * @param type Запрашиваемый тип предмета
     * @return Список предметов данного типа (min=0, max=9)
     */
    public ArrayList<Item> getItemList(ItemType type) {
        ArrayList<Item> itemList = new ArrayList<>();

        for (Item item : items) {
            if ((type == ItemType.FOOD && item instanceof Food) ||
                    (type == ItemType.SCROLL && item instanceof Scroll) ||
                    (type == ItemType.WEAPON && item instanceof Weapon) ||
                    (type == ItemType.POTION && item instanceof Potion)) {
                itemList.add(item);
            }
        }

        return itemList;
    }

    /**
     * Получение списка предметов в виде строки
     *
     * @param items Лист предметов одного типа для выбора (1-9)
     * @return Строка с нумерованным списком предметов
     * Пример: 1) Свиток силы (+1 к силе)
     * 2) Cвиток ловкости (+1 к ловкости)
     * ...
     */
    public ArrayList<String> itemListToMessage(ArrayList<Item> items) {
        ArrayList<String> itemListToString = new ArrayList<>();

        for (int i = 1; i <= items.size(); i++) {
            itemListToString.add(i + ") " + items.get(i - 1));
        }

        return itemListToString;
    }

    /**
     * Получение предмета из рюкзака
     *
     * @param items Список предметов
     * @param index Номер предмета
     * @return Выбранный предмет или null, если под таким номером предмета нет
     */
    public Item getItem(ArrayList<Item> items, int index) {
        if (index <= items.size()) {
            return items.get(index - 1);
        } else {
            return null;
        }
    }

    /**
     * Положить предмет в рюкзак
     *
     * @param item Предмет
     * @return true, если предмет положен в рюкзак; false, если не хватило места
     */
    public boolean putItem(Item item) {
        if (canPut(item.getType())) {
            items.add(item);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Проверка вместимости рюкзака
     *
     * @param type Тип предмета
     * @return true, если предметов данного типа меньше 9; false, если больше
     */
    private boolean canPut(ItemType type) {
        boolean canPut = false;
        final int MAX_OF_ONE_TYPE = 9;
        int count = 0;
        for (Item item : items) {
            if ((type == ItemType.FOOD && item instanceof Food) ||
                    (type == ItemType.SCROLL && item instanceof Scroll) ||
                    (type == ItemType.WEAPON && item instanceof Weapon) ||
                    (type == ItemType.POTION && item instanceof Potion)) {
                count++;
            }
        }
        if (count < MAX_OF_ONE_TYPE) {
            canPut = true;
        }
        return canPut;
    }

}
