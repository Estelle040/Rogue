package ru.rogue.domain.dungeon.generateedge;

import ru.rogue.domain.Cords;

/***
 * Класс Edge представляет собой грань графа
 * поля doorA и doorB представляют собой координаты дверей первой и второй комнаты
 * distance - расстояние между дверьми
 * далее будем собирать все расстояния и определять ближайшее для построения коридора между двумя комнатами
 */
public class Edge {
    private final Cords doorA;
    private final Cords doorB;
    private final int distance;

    public Edge(Cords doorA, Cords doorB) {
        this.doorA = doorA;
        this.doorB = doorB;
        this.distance = calculateDistance(doorA, doorB);
    }

    private int calculateDistance(Cords a, Cords b) {
        int dx = a.x - b.x;  // разница между дверьми по оси X
        int dy = a.y - b.y;  // разница между дверьми по оси Y
        return (int) Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2)); // евклидово расстояние между двумя точками (координатами)
        /*
        Пример:
        координаты а = 3:5
        координаты б = 7:9
        разница по X = 3 - 7 = -4
        разница по X = 5 - 9 = -4
        возводим в квадрат и получается X и Y = 16
        в корне 32 = 5.66 точек, тк инт, то будет = 5, это и будет расстоянием между двумя дверьми
        * */
    }

    public Cords getDoorA() {
        return doorA;
    }

    public Cords getDoorB() {
        return doorB;
    }

    public int getDistance() {
        return distance;
    }
}
