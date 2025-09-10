package ru.rogue.domain.dungeon;

import org.json.simple.parser.ParseException;
import ru.rogue.domain.Cords;
import ru.rogue.domain.entity.Entity;

import java.io.IOException;
import java.util.*;

/**
 * Уровень подземелья - карта из комнат, коридоров и сущностей в них
 */
public class Level {

    /**
     * Ширина поля
     */
    private final int WIDTH = 120;
    /**
     * Высота поля
     */
    private final int HEIGHT = 40;
    /**
     * Индекс уровня подземелья (1-21)
     */
    private int index;
    /**
     * Массив значений клеток поля
     */
    private final FieldType[][] map;
    /**
     * Область видимости уровня для игрока
     */
    private final boolean[][] visibility;
    /**
     * Все сущности на уровне (предметы, сокровища, противники)
     */
    private ArrayList<Entity> entities;
    /**
     * Комнаты уровня
     */
    private final ArrayList<Room> rooms;
    /**
     * Коридоры уровня
     */
    private final ArrayList<Corridor> corridors;
    /**
     * Рандом
     */
    public Random rand = new Random();
    /**
     * Класс, отвечающий за генерацию сущностей на уровне
     */
    private Spawner spawn;

    public Level() throws IOException, ParseException {
        index = 1;
        map = new FieldType[HEIGHT][WIDTH];
        visibility = new boolean[HEIGHT][WIDTH];
        rooms = new ArrayList<>(9);
        corridors = new ArrayList<>();
        createEmptyMap();  // заполнение карты типом NON
        generateRooms();
        chooseStartEndRooms();
        generateCorridors();
        spawn = new Spawner(this);
        entities = spawn.generateEntities();
    }

    public void setIndex(int index) {
        this.index = index;
        spawn = new Spawner(this);
    }

    public FieldType[][] getMap() {
        return map;
    }

    public boolean[][] getVisibility() {
        return visibility;
    }

    public FieldType getFieldElement(int x, int y) {
        if (x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT) {
            return map[y][x];
        } else {
            return FieldType.NON;
        }
    }

    public void setFieldElement(int x, int y, FieldType type) {
        if (x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT) {
            map[y][x] = type;
        }
    }

    public int getIndex() {
        return index;
    }

    public Entity getEntityByIndex(int x, int y) {
        Entity entityByIndex = null;

        for (Entity entity : entities) {
            if (entity.getX() == x && entity.getY() == y) {
                entityByIndex = entity;
            }
        }

        return entityByIndex;
    }

    public ArrayList<Entity> getEntities() {
        return entities;
    }

    public ArrayList<Room> getRooms() {
        return rooms;
    }

    public int getWIDTH() {
        return WIDTH;
    }

    public int getHEIGHT() {
        return HEIGHT;
    }

    /**
     * Получение свободных координат
     *
     * @return Массив свободных координат в комнатах
     * Для генерации предметов
     */
    public ArrayList<Cords> getFreeCords() {
        ArrayList<Cords> freeCords = new ArrayList<>();

        for (int y = 0; y < HEIGHT; y++) {  // Проходим по строкам
            for (int x = 0; x < WIDTH; x++) {  // Проходим по столбцам
                if (map[y][x] == FieldType.FREE) {  // Проверяем значение
                    freeCords.add(new Cords(x, y));  // Добавляем координаты
                }
            }
        }

        return freeCords; // Возвращаем список координат
    }

    /**
     * Получение свободных координат (кроме стартовой комнаты)
     *
     * @return Массив свободных координат в комнатах (кроме стартовой)
     * Для генерации противников
     */
    public ArrayList<Cords> getFreeCordsExceptStartRoom() {
        ArrayList<Cords> freeCords = new ArrayList<>();
        Cords checkStart = new Cords(0, 0);

        Room startRoom = rooms.stream()
                .filter(Room::isStart)
                .findFirst().orElse(rooms.get(0));

        for (int y = 0; y < HEIGHT; y++) {  // Проходим по строкам
            for (int x = 0; x < WIDTH; x++) {  // Проходим по столбцам
                checkStart.x = x;
                checkStart.y = y;
                if (map[y][x] == FieldType.FREE && !startRoom.getCords().contains(checkStart)) {  // Проверяем значение
                    freeCords.add(new Cords(x, y));  // Добавляем координаты
                }
            }
        }

        return freeCords; // Возвращаем список координат
    }

    /**
     * Генерация следующего уровня
     */
    public void next() throws IOException, ParseException {
        index++;
        entities.clear();
        rooms.clear();
        corridors.clear();
        if (index <= 21) {
            createEmptyMap();
            generateRooms();
            chooseStartEndRooms();
            generateCorridors();
            entities = new Spawner(this).generateEntities();
        }
        if(index == 22)
            return;
    }

    /**
     * Заполнение массива карты пустыми клетками
     */
    private void createEmptyMap() {
        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                map[i][j] = FieldType.NON;
                visibility[i][j] = false;
            }
        }
    }

    /**
     * Уровень делится на 9 секторов одинакового размера, в каждом - по комнате
     */
    private void generateRooms() {

        int sectorWidth = WIDTH / 3;
        int sectorHeight = HEIGHT / 3;

        for (int i = 0; i < 3; i++) {  // 3 сектора по ОУ
            for (int j = 0; j < 3; j++) {  // 3 сектора по ОХ
                Room room = new Room(this);
                room.X_position = rand.nextInt(j * sectorWidth + room.columns / 2 + 1,
                        (j + 1) * sectorWidth - room.columns / 2 - 1);
                room.Y_position = rand.nextInt(i * sectorHeight + room.rows / 2 + 1,
                        (i + 1) * sectorHeight - room.rows / 2 - 1);
                room.setFieldTypeFree();
                generateDoorsForSector(room, j, i);
                rooms.add(room);
            }
        }
    }

    /**
     * Определяем на основе сектора где у комнаты находится двери.
     * Размещаем гарантированно одну дверь, остальные - с определенной вероятностью.
     *
     * @param room    Указатель на комнату
     * @param sectorX Индекс сектора по ОХ (0-2)
     * @param sectorY Индекс сектора по ОУ (0-2)
     */
    private void generateDoorsForSector(Room room, int sectorX, int sectorY) {
        List<Integer> possibleSides = new ArrayList<>();

        if (sectorY > 0) {
            possibleSides.add(0); // Верх
        }
        if (sectorY < 2) {
            possibleSides.add(1); // Низ
        }
        if (sectorX > 0) {
            possibleSides.add(2); // Лево
        }
        if (sectorX < 2) {
            possibleSides.add(3); // Право
        }

        for (Integer possibleSide : possibleSides) {
            room.placeDoor(possibleSide);  // пока размещаем все возможные двери
        }
    }

    /**
     * Соединение комнат коридорами
     */
    private void generateCorridors() {
        int thisIndex;
        Corridor corridor;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                thisIndex = i * 3 + j;

                if (thisIndex % 2 == 1) {
                    if (i > 0) { // Верх
                        corridor = new Corridor(rooms.get(thisIndex).getTopDoor(),
                                rooms.get(thisIndex - 3).getBottomDoor(), this);
                        corridor.createVertical();
                        corridors.add(corridor);
                    }
                    if (i < 2) { // Низ
                        corridor = new Corridor(rooms.get(thisIndex).getBottomDoor(),
                                rooms.get(thisIndex + 3).getTopDoor(), this);
                        corridor.createVertical();
                        corridors.add(corridor);
                    }
                    if (j > 0) { // Лево
                        corridor = new Corridor(rooms.get(thisIndex).getLeftDoor(),
                                rooms.get(thisIndex - 1).getRightDoor(), this);
                        corridor.createHorizontal();
                        corridors.add(corridor);
                    }
                    if (j < 2) { // Право
                        corridor = new Corridor(rooms.get(thisIndex).getRightDoor(),
                                rooms.get(thisIndex + 1).getLeftDoor(), this);
                        corridor.createHorizontal();
                        corridors.add(corridor);
                    }
                }
            }
        }
        deleteRandomCorridors();
    }

    /**
     * Удаление двух случайных коридоров
     * Гарантировано не нарушается связность подземелья
     */
    private void deleteRandomCorridors() {
        int randomCorridorIndex = rand.nextInt(12);
        corridors.get(randomCorridorIndex).removeCorridor();
        corridors.remove(randomCorridorIndex);
        corridors.get(randomCorridorIndex % 11).removeCorridor();
        corridors.remove(randomCorridorIndex % 11);
    }

    /**
     * Определение индексов стартовой и финальной комнат (случайным образом)
     * Добавление соответствующих маркеров для выбранных комнат
     */
    private void chooseStartEndRooms() {
        int startRoom = rand.nextInt(rooms.size());
        setRoomVisibility(rooms.get(startRoom), true);
        makeBordersVisible(rooms.get(startRoom));
        int endRoom;

        do {
            endRoom = rand.nextInt(rooms.size()); // генерируем индекс финальной комнаты
        } while (endRoom == startRoom);  // пока он не будет отличаться от стартовой

        rooms.get(startRoom).setStart();
        rooms.get(endRoom).spawnPortal();  // в последней комнате сразу размещаем портал
    }

    /**
     * Делает комнату видимой/не видимой для персонажа
     *
     * @param room    Комната
     * @param visible Установить видимость/не видимость
     */
    public void setRoomVisibility(Room room, boolean visible) {
        for (Cords cords : room.getCords()) {
            visibility[cords.y][cords.x] = visible;
        }
    }

    /**
     * Сделать границы комнаты видимыми для персонажа
     *
     * @param room Комната
     */
    public void makeBordersVisible(Room room) {
        for (int i = room.X_position - room.columns / 2; i <= room.X_position + room.columns / 2; i++) {
            for (int j = room.Y_position - room.rows / 2; j <= room.Y_position + room.rows / 2; j++) {
                if (i == room.X_position - room.columns / 2 || i == room.X_position + room.columns / 2 ||
                        j == room.Y_position - room.rows / 2 || j == room.Y_position + room.rows / 2) {
                    visibility[j][i] = true;
                }
            }
        }
    }

    /**
     * Делает видимой ближайшую клетку коридора
     *
     * @param x Положение персонажа
     * @param y Положение персонажа
     */
    public void makeCorridorVisible(int x, int y) {
        visibility[y][x] = true;
        if (map[y + 1][x] == FieldType.CORRIDOR || map[y + 1][x] == FieldType.DOOR) {
            visibility[y + 1][x] = true;
        }
        if (map[y - 1][x] == FieldType.CORRIDOR || map[y - 1][x] == FieldType.DOOR) {
            visibility[y - 1][x] = true;
        }
        if (map[y][x + 1] == FieldType.CORRIDOR || map[y][x + 1] == FieldType.DOOR) {
            visibility[y][x + 1] = true;
        }
        if (map[y][x - 1] == FieldType.CORRIDOR || map[y][x - 1] == FieldType.DOOR) {
            visibility[y][x - 1] = true;
        }
    }

    public Room findRoomByDoor(int x, int y) {
        for (Room room : rooms) {
            for (Cords door : room.getCordsDoors()) {
                if (door.x == x && door.y == y) {
                    return room;
                }
            }
        }

        return null;
    }

}
