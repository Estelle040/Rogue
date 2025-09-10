package ru.rogue;

import org.json.simple.parser.ParseException;
import ru.rogue.controller.Controller;
import ru.rogue.controller.UserAction;
import ru.rogue.domain.GameSession;
import ru.rogue.presentation.Frontend;

import java.io.IOException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException, ParseException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter your name to start the game:");
        String name = scanner.nextLine();
        gameCycle(name);
    }

    private static void gameCycle(String name) throws IOException, ParseException {
        GameSession rogueModel = new GameSession(name);
        Controller controller = new Controller(rogueModel);
        Frontend view = new Frontend(controller);
        char inputChar;

        do {
            inputChar = showMainMenu(view);
            handleMenuSelection(inputChar, controller, view);
        } while (inputChar != 'q' && inputChar != 'x' && inputChar != 's');

        if (inputChar != 'q')
            gameLoop(rogueModel, controller, view, name);
    }

    private static char showMainMenu(Frontend view) throws IOException {
        view.displayMenu();
        char inputChar;
        do {
            inputChar = view.input();
        } while (inputChar != 'x' && inputChar != 's' && inputChar != 'q' && inputChar != 'y');
        return inputChar;
    }

    private static void handleMenuSelection(char inputChar, Controller controller, Frontend view) throws IOException, ParseException {
        switch (inputChar) {
            case 'x' -> view.displayGame();
            case 's' -> loadGameSession(controller, view);
            case 'y' -> checkAttempted(view, controller);
            case 'q' -> view.close();
        }
    }

    private static void checkAttempted(Frontend view, Controller controller) throws IOException, ParseException {
        var data = controller.loadStatisticsOnAttempted();
        view.displayAttempt(data);
        char inputChar;
        do {
            inputChar = view.input();
        } while (inputChar != 'q');
    }

    private static void loadGameSession(Controller controller, Frontend view) throws IOException, ParseException {
        controller.loadGame();
        view.resetController(controller);
        view.displayGame();
    }

    private static void gameLoop(GameSession rogueModel, Controller controller, Frontend view, String name) throws IOException, ParseException {

        char inputChar = ' ';
        while (rogueModel.isGameRunning() && inputChar != 'q' && !controller.isGameWin()) {
            inputChar = view.input();
            UserAction userAction = controller.userInput(inputChar);
            if (userAction != null) {
                processUserAction(userAction, controller, view);
            }
            if (inputChar == 'q') {
                handleGameEnd(controller, view, name, false, false);
                inputChar = ' ';
            }
            if (!rogueModel.isGameRunning()) {  // поражение
                handleGameEnd(controller, view, name, false, true);
                inputChar = ' '; // сбрасываем inputChar, если во время игры нажали выход и грузимся заново
            }
        }

        if (controller.isGameWin())
            handleGameEnd(controller, view, name, true, true);
    }

    private static void processUserAction(UserAction userAction, Controller controller, Frontend view) throws IOException, ParseException {
        controller.userAction(userAction);

        if (userAction == UserAction.TAKE_WEAPON || userAction == UserAction.DRINK_POTION ||
                userAction == UserAction.READ_SCROLL || userAction == UserAction.EAT_FOOD) {

            view.displayGame();
            char inputChar = view.input();
            controller.userActionWithItem(Character.getNumericValue(inputChar));

        } else {
            controller.enemyAction();
        }

        view.displayGame();
    }

    private static void handleGameEnd(Controller controller, Frontend view, String name, boolean is_win, boolean isGameEnded) throws IOException, ParseException {
        char inputChar;
        if (is_win) {
            view.displayVictory();
            view.displayStatistics();
        } else if (!isGameEnded) {
            view.displayExitFromCurrentGame();
        } else {
            view.displayDefeat();
            view.displayStatistics();
        }
        controller.saveGame();

        do {
            inputChar = view.input();
        } while (inputChar != 'q');

        view.displayMenu();

        do {
            inputChar = view.input();
            if (inputChar == 'x') {
                controller.restartSession(name);
                view.resetController(controller);
                view.displayGame();
                break;
            }
            if (inputChar == 's') {
                loadGameSession(controller, view);
                break;
            }
            if (inputChar == 'y') {
                checkAttempted(view, controller);
                view.displayMenu();
            }
            if (inputChar == 'q') {
                view.close();
                break;
            }
        } while (true);
    }
}
