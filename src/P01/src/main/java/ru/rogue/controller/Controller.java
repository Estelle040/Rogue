package ru.rogue.controller;

import org.json.simple.parser.ParseException;
import ru.rogue.datalayer.DataManager;
import ru.rogue.domain.GameSession;
import ru.rogue.domain.entity.person.MainCharacter;
import java.io.IOException;
import java.util.ArrayList;

public class Controller {

    private final GameSession session;
    private final DataManager dataManager;

    public Controller(GameSession session) throws IOException, ParseException {
        this.session = session;
        dataManager = new DataManager();
    }

    public UserAction userInput(char input) {
        return switch (input) {
            case 'x' -> UserAction.START;
            case 'q' -> UserAction.EXIT;


            case 'w' -> UserAction.UP;
            case 'a' -> UserAction.LEFT;
            case 's' -> UserAction.DOWN;
            case 'd' -> UserAction.RIGHT;

            case 'h' -> UserAction.TAKE_WEAPON;
            case 'j' -> UserAction.EAT_FOOD;
            case 'k' -> UserAction.DRINK_POTION;
            case 'e' -> UserAction.READ_SCROLL;

            default -> null;
        };
    }

    public void userAction(UserAction action) throws IOException, ParseException {
        switch (action) {
            case EXIT -> {
                session.switchGameStatus();
            } // тут подумать как можно правильно выходить из игры наверное
            case UP, DOWN, LEFT, RIGHT -> session.moveCharacter(action);
            case TAKE_WEAPON, EAT_FOOD, DRINK_POTION, READ_SCROLL -> session.openBackpack(action);
            default -> {
            }
        }
    }

    public void restartSession(String name) throws IOException, ParseException {
        session.restartGame(name);
    }

    public void userActionWithItem(int itemIndex) {
        session.useItem(itemIndex);
    }

    public void enemyAction() {
        session.enemyAction();
        if (session.getCharacterHealth() <= 0) // если после движения врагов здоровье закончилось
            session.switchGameStatus(); // переводим игру в завершенную
    }

    public MainCharacter getCharacter() {
        return session.getCharacter();
    }

    public GameSession getSession() {
        return session;
    }

    public ArrayList<String> getMessages() {
        return session.getMessages();
    }

    public void saveGame() {
        dataManager.saveSession(session);
    }
    public boolean isCanLoadOldSession(){
        return dataManager.checkIsValidGame();
    }
    public void loadGame() throws IOException, ParseException {
        dataManager.loadSession(session);
    }

    public ArrayList<String> loadStatisticsOnAttempted() throws IOException, ParseException {
        return dataManager.getAttemptsInfo();
    }

    public boolean isGameWin(){
        return session.isGameWin();
    }
}
