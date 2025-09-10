package ru.rogue.domain.dungeon;

import ru.rogue.domain.Cords;

import java.util.ArrayList;

/** Коридоры между комнатами */
public class Corridor {

    /** Первая дверь */
    private final Cords doorA;
    /** Вторая дверь */
    private final Cords doorB;
    /**  */
    private final ArrayList<Cords> cords;
    /** Указатель на уровень */
    private final Level level;

    public Corridor(Cords doorA, Cords doorB, Level level) {
        cords = new ArrayList<>();
        this.doorA = doorA;
        this.doorB = doorB;
        this.level = level;
    }

    /**
     * Создание горизонтального коридора
     */
    public void createHorizontal() {
        Cords turnPointOne = new Cords(0, 0);
        Cords turnPointTwo = new Cords(0, 0);

        turnPointOne.x = doorA.x - (doorA.x - doorB.x) / 2;
        turnPointOne.y = doorA.y;
        turnPointTwo.x = turnPointOne.x;
        turnPointTwo.y = doorB.y;

        drawHorizontal(doorA, turnPointOne);
        cords.add(turnPointOne);
        drawVertical(turnPointOne, turnPointTwo);
        cords.add(turnPointTwo);
        drawHorizontal(turnPointTwo, doorB);

        corridorToMap();
    }

    /**
     * Создание вертикального коридора
     */
    public void createVertical() {
        Cords turnPointOne = new Cords(0, 0);
        Cords turnPointTwo = new Cords(0, 0);

        turnPointOne.x = doorA.x;
        turnPointOne.y = doorA.y - (doorA.y - doorB.y) / 2;
        turnPointTwo.x = doorB.x;
        turnPointTwo.y = turnPointOne.y;

        drawVertical(doorA, turnPointOne);
        cords.add(turnPointOne);
        drawHorizontal(turnPointOne, turnPointTwo);
        cords.add(turnPointTwo);
        drawVertical(turnPointTwo, doorB);

        corridorToMap();
    }

    public void removeCorridor() {
        level.setFieldElement(doorA.x, doorA.y, FieldType.BORDER);
        level.setFieldElement(doorB.x, doorB.y, FieldType.BORDER);
        for (Cords cord : cords) {
            level.setFieldElement(cord.x, cord.y, FieldType.NON);
        }
    }

    /**
     * Прямой горизонтальный отрезок
     */
    private void drawHorizontal(Cords pointA, Cords pointB) {
        int minX = Math.min(pointA.x, pointB.x);
        int maxX = Math.max(pointA.x, pointB.x);
        for (int i = minX + 1; i < maxX; i++) {
            cords.add(new Cords(i, pointA.y));
        }
    }

    /**
     * Прямой вертикальный отрезок
     */
    private void drawVertical(Cords pointA, Cords pointB) {
        int minY = Math.min(pointA.y, pointB.y);
        int maxY = Math.max(pointA.y, pointB.y);
        for (int i = minY + 1; i < maxY; i++) {
            cords.add(new Cords(pointA.x, i));
        }
    }

    /**
     * Отрисовка коридора на поле
     */
    private void corridorToMap() {
        for (Cords cord : cords) {
            level.setFieldElement(cord.x, cord.y, FieldType.CORRIDOR);
        }
    }

}
