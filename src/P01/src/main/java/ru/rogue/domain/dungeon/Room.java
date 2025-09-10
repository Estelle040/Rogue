package ru.rogue.domain.dungeon;

import ru.rogue.domain.Cords;

import java.util.*;

/** Комната */
public class Room {

    /** Массив координат, принадлежащих комнате */
    private final ArrayList<Cords> cords;
    /** Массив координат дверей в комнате */
    private final ArrayList<Cords> cordsDoors;
    /** Указатель на уровень */
    private final Level level;
    /** Маркер стартовой комнаты */
    private boolean isStart;
    /** Генератор случайных чисел */
    private final Random rand;

    /** Координаты центра комнаты по ОХ */
    protected int X_position;
    /** Координаты центра комнаты по ОУ */
    protected int Y_position;
    /** Количество строк (высота комнаты) */
    protected final int rows;
    /** Количество столбцов (ширина комнаты) */
    protected final int columns;


    public Room(Level level) {
        rand = new Random();
        rows = rand.nextInt(7, 12);  // временно поставила маленькие числа
        columns = rand.nextInt(14, 30);
        this.level = level;
        cordsDoors = new ArrayList<>();
        cords = new ArrayList<>();
    }

    public ArrayList<Cords> getCords() {
        return cords;
    }

    public boolean isStart() {
        return isStart;
    }

    public void setStart() {
        isStart = true;
    }

    public Cords getTopDoor() {
        int topY = Y_position - rows / 2;
        return cordsDoors.stream()
                .filter(door -> door.y == topY)
                .findFirst().orElse(null);
    }

    public Cords getBottomDoor() {
        int bottomY = Y_position + rows / 2;
        return cordsDoors.stream()
                .filter(door -> door.y == bottomY)
                .findFirst().orElse(null);
    }

    public Cords getLeftDoor() {
        int leftX = X_position - columns / 2;
        return cordsDoors.stream()
                .filter(door -> door.x == leftX)
                .findFirst().orElse(null);
    }

    public Cords getRightDoor() {
        int rightX = X_position + columns / 2;
        return cordsDoors.stream()
                .filter(door -> door.x == rightX)
                .findFirst().orElse(null);
    }

    public ArrayList<Cords> getCordsDoors() {
        return cordsDoors;
    }

    /**
     * На основе выбранной стороны устанавливает дверь.
     * Добавляет в список doors координаты созданной двери.
     * Координаты переводятся в глобальные для Level.
     * @param side - Сторона куда будет устанавливаться дверь.
     */
    public void placeDoor(int side) {
        int x_pos = X_position;
        int y_pos = Y_position;

        switch (side) {
            case 0: // Верхняя граница
                y_pos = Y_position - rows / 2; // Верхняя часть комнаты
                x_pos += rand.nextInt(- columns / 2 + 1, columns / 2); // Смещаемся по горизонтали
                break;
            case 1: // Нижняя граница
                y_pos = Y_position + rows / 2; // Нижняя часть комнаты
                x_pos += rand.nextInt(- columns / 2 + 1, columns / 2);
                break;
            case 2: // Левая граница
                x_pos = X_position - columns / 2; // Левая часть комнаты
                y_pos += rand.nextInt(- rows / 2 + 1, rows / 2); // Смещаемся по вертикали
                break;
            case 3: // Правая граница
                x_pos = X_position + columns / 2; // Правая часть комнаты
                y_pos += rand.nextInt(- rows / 2 + 1, rows / 2);
                break;
        }
        level.setFieldElement(x_pos, y_pos, FieldType.DOOR);
        cordsDoors.add(new Cords(x_pos, y_pos));
    }

    /**
     * Размещение портала на случайной клетке финальной комнаты
     */
    public void spawnPortal() {
        Cords portalCords = cords.get(rand.nextInt(cords.size()));  // выбираем рандомные координаты
        level.setFieldElement(portalCords.x, portalCords.y, FieldType.STAIRS);  // назначаем клетку порталом
    }

    /**
     * Относительно центральных координат выстраивается комната
     * Добавление координат комнаты в соответствующий массив объекта комнаты
     * Обновление клеток карты уровня
     */
    protected void setFieldTypeFree() {
        for (int i = this.X_position - columns / 2; i <= this.X_position + columns / 2; i++)
            for (int j = this.Y_position - rows / 2; j <= this.Y_position + rows / 2; j++) {

                //сразу обозначаем границы комнаты на карте
                if (i == this.X_position - columns / 2 || i == this.X_position + columns / 2 ||
                        j == this.Y_position - rows / 2 || j == this.Y_position + rows / 2) {
                    level.setFieldElement(i, j, FieldType.BORDER);
                } else {
                    level.setFieldElement(i, j, FieldType.FREE);
                    cords.add(new Cords(i, j));  // добавляем координаты комнаты в массив
                }
            }
    }

}
