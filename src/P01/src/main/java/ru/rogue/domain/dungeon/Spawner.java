package ru.rogue.domain.dungeon;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import ru.rogue.domain.entity.Entity;
import ru.rogue.domain.entity.item.Treasure;
import ru.rogue.domain.entity.item.food.Food;
import ru.rogue.domain.entity.item.potion.Potion;
import ru.rogue.domain.entity.item.scroll.Scroll;
import ru.rogue.domain.entity.item.weapon.Weapon;
import ru.rogue.domain.entity.person.enemy.*;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

import static java.lang.Math.abs;

/**
 * Класс генерации сущностей на уровне
 * С каждым новым уровнем повышается количество и сложность противников,
 * снижается количество полезных предметов и повышается количество сокровищ.
 */
public class Spawner {

    /** Массив сущностей для передачи на уровень */
    ArrayList<Entity> entities;
    /** Указатель на уровень */
    Level level;

    public Spawner(Level level) {
        entities = new ArrayList<>();
        this.level = level;
    }

    /**
     * Генерация сущностей (противников, предметов, сокровищ)
     * @throws IOException Ошибка чтения файла.
     * @throws ParseException Ошибка внутри json-файла.
     * Используются данные из json-таблиц в resources
     */
    public ArrayList<Entity> generateEntities() throws IOException, ParseException {
        String fileName = "src/P01/src/main/resources/" + switch (level.getIndex()) {
            case 1, 2, 3, 4 -> "difficultyLevel1to4.json";
            case 5, 6, 7, 8, 9 -> "difficultyLevel5to9.json";
            case 10, 11, 12, 13, 14 -> "difficultyLevel10to14.json";
            case 15, 16, 17, 18, 19 -> "difficultyLevel15to19.json";
            case 20, 21 -> "difficultyLevel20to21.json";
            default -> "";
        };

        JSONObject j = (JSONObject) new JSONParser()
                .parse(new FileReader(fileName));

        generateTreasure(Math.toIntExact((Long) j.get("treasure")));
        generateFood(Math.toIntExact((Long) j.get("food")));
        generatePotion(Math.toIntExact((Long) j.get("potion")));
        generateScroll(Math.toIntExact((Long) j.get("scroll")));
        generateWeapon(Math.toIntExact((Long) j.get("weapon")));
        generateGhost(Math.toIntExact((Long) j.get("ghost")));
        generateSnake(Math.toIntExact((Long) j.get("snake")));
        generateZombie(Math.toIntExact((Long) j.get("zombie")));
        generateOgre(Math.toIntExact((Long) j.get("ogre")));
        generateVampire(Math.toIntExact((Long) j.get("vampire")));

        return entities;
    }

    private void generateTreasure(int n) {
        for (int i = 0; i < n; i++) {
            Treasure treasure = new Treasure(level.getIndex());
            treasure.spawn(level);
            entities.add(treasure);
        }
    }

    private void generateFood(int n) {
        for (int i = 0; i < n; i++) {
            Food food = new Food();
            food = food.randomFood(abs(level.rand.nextInt()));
            food.spawn(level);
            entities.add(food);
        }
    }

    private void generatePotion(int n) {
        for (int i = 0; i < n; i++) {
            Potion potion = new Potion();
            potion = potion.randomPotion(abs(level.rand.nextInt()));
            potion.spawn(level);
            entities.add(potion);
        }
    }

    private void generateScroll(int n) {
        for (int i = 0; i < n; i++) {
            Scroll scroll = new Scroll();
            scroll = scroll.randomScroll(abs(level.rand.nextInt()));
            scroll.spawn(level);
            entities.add(scroll);
        }
    }

    private void generateWeapon(int n) {
        for (int i = 0; i < n; i++) {
            Weapon weapon = new Weapon();
            weapon = weapon.randomWeapon(abs(level.rand.nextInt()));
            weapon.spawn(level);
            entities.add(weapon);
        }
    }

    private void generateGhost(int n) {
        for (int i = 0; i < n; i++) {
            Ghost ghost = new Ghost();
            ghost.spawn(level);
            entities.add(ghost);
        }
    }

    private void generateSnake(int n) {
        for (int i = 0; i < n; i++) {
            Snake snake = new Snake();
            snake.spawn(level);
            entities.add(snake);
        }
    }

    private void generateZombie(int n) {
        for (int i = 0; i < n; i++) {
            Zombie zombie = new Zombie();
            zombie.spawn(level);
            entities.add(zombie);
        }
    }

    private void generateOgre(int n) {
        for (int i = 0; i < n; i++) {
            Ogre ogre = new Ogre();
            ogre.spawn(level);
            entities.add(ogre);
        }
    }

    private void generateVampire(int n) {
        for (int i = 0; i < n; i++) {
            Vampire vampire = new Vampire();
            vampire.spawn(level);
            entities.add(vampire);
        }
    }

}
