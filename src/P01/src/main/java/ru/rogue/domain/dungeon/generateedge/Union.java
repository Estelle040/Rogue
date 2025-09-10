package ru.rogue.domain.dungeon.generateedge;

import ru.rogue.domain.Cords;

import java.util.HashMap;
import java.util.Map;

/**
 * Класс Union — помогает отслеживать, какие двери соединены между собой.
 * Использует структуру «неявного» графа — через родительские связи.
 */
public class Union {
    // Хранит информацию о родителе каждой двери.
    // Ключ — сама дверь, значение — её родительская дверь.
    private final Map<Cords, Cords> parent = new HashMap<>();

    /**
     * Добавляет дверь в систему соединений.
     * На момент добавления дверь ещё ни с кем не соединена,
     * поэтому она сама себе родитель.
     * @param door Координаты двери в формате {x, y}
     */
    public void add(Cords door) {
        parent.put(door, door); // Сама себе родитель
    }

    /**
     * Находит корневую дверь (главного «представителя» группы) для текущей двери.
     * @param door Координаты двери
     * @return Координаты корневой двери группы
     */
    public Cords find(Cords door) {
        // Если текущая дверь не является своей же родительской, значит, она часть группы
        if (parent.get(door) != door) {
            // Сжимаем путь: присваиваем текущей двери её корневого родителя
            parent.put(door, find(parent.get(door)));
        }
        return parent.get(door);
    }

    /**
     * Объединяет две двери в одну группу, соединяя их.
     * Находит корневых родителей обеих дверей и объединяет их.
     *
     * @param doorA Первая дверь
     * @param doorB Вторая дверь
     */
    public void union(Cords doorA, Cords doorB) {
        Cords rootA = find(doorA); // Находим корень для первой двери
        Cords rootB = find(doorB); // Находим корень для второй двери

        // Если корни разные — объединяем группы
        if (rootA != rootB) {
            parent.put(rootA, rootB); // Подвешиваем один корень к другому
        }
    }

    /**
     * Проверяет, соединены ли две двери.
     * Две двери соединены, если у них общий корень.
     *
     * @param doorA Первая дверь
     * @param doorB Вторая дверь
     * @return true, если двери соединены, иначе false
     */
    public boolean connected(Cords doorA, Cords doorB) {
        return find(doorA) == find(doorB); // Проверяем, имеют ли двери одного родителя
    }
}
