package ru.rogue.domain.entity.person.enemy;

import ru.rogue.domain.Cords;

import java.util.Random;

/** Приведение: высокая ловкость; низкая сила, враждебность и здоровье */
public class Ghost extends Enemy {

    /** Видимость приведения (да/нет) */
    private boolean isVisible;

    public Ghost() {
        super(10, 10, 32, 8, 2, 32);
        isVisible = true;
    }

    public boolean isVisible() {
        return isVisible;
    }

    /**
     * Паттерн движения приведения.
     * Приведение телепортируется в пределах 4 клеток от текущего местоположения
     */
    @Override
    public void movingPattern() {
        nextCords.clear();

        for (int i = this.x - 4; i < this.x + 4; i++) {
            if (i > 0 && i < 240) {  // не выходим за границы поля

                for (int j = this.y - 4; j < this.y + 4; j++) {
                    if (j > 0 && j < 120) {  // не выходим за границы поля

                        nextCords.add(new Cords(i, j));
                    }
                }
            }
        }

        Random rnd = new Random();
        int visibility = rnd.nextInt(10);
        isVisible = visibility >= 3;  // с вероятностью 1/3 приведение становится невидимым
    }

    @Override
    public String toString() {
        return "Приведение (" + health + "/" + maxHealth + " HP)";
    }

}
