package ru.rogue.presentation;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import ru.rogue.controller.Controller;
import ru.rogue.controller.FieldView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Класс отрисовки игры
 */
public class Frontend {

    /**
     * Контроллер
     */
    private Controller controller;
    /**
     * Класс-переводчик модели в представление
     */
    private FieldView view;
    /**
     * Высота окна терминала
     */
    private final int FIELD_HEIGHT;
    /**
     * Ширина окна терминала
     */
    private final int FIELD_WIDTH;
    /**
     * Окно терминала
     */
    private final Screen screen;

    public Frontend(Controller controller) throws IOException {
        this.controller = controller;
        view = new FieldView(controller.getSession().getLevel());
        FIELD_HEIGHT = controller.getSession().getLevel().getHEIGHT();
        FIELD_WIDTH = controller.getSession().getLevel().getWIDTH();

        DefaultTerminalFactory terminalFactory = new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(FIELD_WIDTH + 50, FIELD_HEIGHT + 3));

        screen = new TerminalScreen(terminalFactory.createTerminal());
        screen.startScreen();
        screen.setCursorPosition(null);
    }

    /**
     * Чтение ввода
     *
     * @return Ввод пользователя (char)
     */
    public char input() throws IOException {
        KeyStroke input;

        do {
            input = screen.readInput();
        } while (input.getKeyType() != KeyType.Character);

        return input.getCharacter();
    }

    /**
     * Отрисовка данных из модели и контроллера
     */
    public void displayGame() throws IOException {
        screen.clear();
        displayField();
        displayInfo();
        displayStatus();
        screen.newTextGraphics().setForegroundColor(TextColor.ANSI.WHITE_BRIGHT).putString
                (controller.getCharacter().getX(), controller.getCharacter().getY(), "@");
        screen.refresh();
    }

    public void close() throws IOException {
        screen.close();
    }

    /**
     * Отображение меню (пока примитивное)
     */
    public void displayMenu() throws IOException {
        screen.clear();
        screen.newTextGraphics().putString(0, 0, "                                                                       .....::::..:::--=-.....:...    ....::.  ...:-=-==:::::=+=+==+++@@*#@@@#*=-:....    ..:=*@@@@%*+====----");
        screen.newTextGraphics().putString(0, 1, "                                                                       ....::::---:::-==......::.........:::......:-=..-----=:-==+=::---==*#@@@*+=:........:-+#@@@#*=-:.:-::::");
        screen.newTextGraphics().putString(0, 2, "                                                                      ....:::::==+=::=---....::--.......:::--...:::=:........::.:-......:-+#%@@%#++#%%*=---==*#@@@*=:....-:::-");
        screen.newTextGraphics().putString(0, 3, "                                                                     .....::::--.-+-=::--....::-==:::-::::-==..:::--..      ......   ...:-+#@@@@%@@%%###=+%*#@@@#+-:.....----:");
        screen.newTextGraphics().putString(0, 4, "                                                                    .....:::::=...:=-.---....::-==-:::-::-=:=::::-=..                 ..-+@@@@@@@@@@@@++@+@@@@#+-:.. ....==-::");
        screen.newTextGraphics().putString(0, 5, "                                                                    ....:::::+:.......:--:...:-=:+---=++-=::=::--..                   ..=%@@@@@@@@@@@%@*%++@+=-::.........-=::");
        screen.newTextGraphics().putString(0, 6, "                                                                    ....::::=:.........:=-..:--=.:-::..==:.:=::=...                   ..-%%**%@@@@@@@@@#*%%##*##**++-......=::");
        screen.newTextGraphics().putString(0, 7, "                                                                   ....:::::=..........:-=..::--...........:=---..                     ..:#@@%@@@@@@@@@@%+==---=*%##=......=::");
        screen.newTextGraphics().putString(0, 8, "                                                                  .....::::--...........-+-:::--..  .......:===:..                     ...-@+#@@@@@@@@@@@@@%####%#+:..  ...=:-");
        screen.newTextGraphics().putString(0, 9, "                                                                  ....:::::=............-=+--:-:..     . ...===..                      ..-%=:-+@@@@@@%@@@@*####+:...    ...+-=");
        screen.newTextGraphics().putString(0, 10, "                                                                 .....::::=-..:+****++****+=--=.. .....   ..-+=..                    ..=@@+=%@#=#+==-=#@@#*=*-...       ...===");
        screen.newTextGraphics().putString(0, 11, "                                                                 ....:::::=...:+*********#++=-=.. ..      ..:+=...       ...........:=#*@@@@@%==#+:.:+@=:+=:+=:.....    ......");
        screen.newTextGraphics().putString(0, 12, " ..:::::::::----:....      ....::---:...         ...::----::::...::::----=:.....:----==---=+==-:::::::::-:...=:.      ..:*****#+-=**-..:*@#+**%@@%#@@#*++##*####+:...         ");
        screen.newTextGraphics().putString(0, 13, "   :=++++==++++++++=.......:-====++++++=...... ..:-====+++++++==:.=+++++====:....=++++====++++++++++++++++=-....   ....**:..:=#@@=.. .:*=+%%@@#=+@@+-==++#%%#+==#-...    .....");
        screen.newTextGraphics().putString(0, 14, "   .:=+*%%####%%%%%%%#=..:-====++++*%@@@@#=....:-====+++*%%@@@@%##*=+#%%######+...=+%%%######%%%%###%%%%%%%%%+..   ..:#=...-%@@%@=:.:+*:.=%%%:.:%@##%###**#%###*-...     ...--");
        screen.newTextGraphics().putString(0, 15, "   .:==+*@@@@@@@@@@@@@@@+====+++%@@@@@@@@@@@#.:===+++*@@@@@@@@@@@@%-=*%@@@@@@-. ...=*%@@@@+=+#@@@@@@@@@@@@@@@@..   ..**:..-%@@@+%@=*%-..-%=...:%@%=*####**#%##*:...     ...-+=");
        screen.newTextGraphics().putString(0, 16, "   .:==++*@@@@*:==++@@@@@+++++#@@@%...-+@@@@@@+=+++*@@@@:......=@@%-=+*%@@@@*=:.. .=++#@@*.=+*#@@@@+.::....*@@:.   ..+%-::#@@%+:+@#-..:*@-...-@@%%%+#*+#=+*%+#*:...     ...-=+");
        screen.newTextGraphics().putString(0, 17, "   .:==+++@@@@#===++%@@@@*+++@@@@:....:=+*@@@@@*++#@@@#.....  ..:@@-=++#@@@@*+:....=++*@@=.=+*#@@@@#+++==-..-@..   ..-@@++@@#%-:%%::-%*-:..-%@@@%#%+##-#-+#%###:...     ...-==");
        screen.newTextGraphics().putString(0, 18, "   ..==+++@@@@%++++*@@@@#+++@@@@+    .:=++#@@@@@+*@@@@..:-------:.:-=+*#@@@@*+-....=++*@@=.=+*#@@@@%*#***#@=.   ...:#*+@@@@@@*##--=%+:...:*@@*#==##+##-*-*###=#....    ....=-:");
        screen.newTextGraphics().putString(0, 19, "   ..==+++@@@@@@@@@@@@*=+++%@@@@:.   .:=+++@@@@@*@@@@@...-+++++++====+*#@@@@*=+=:..=++*@@=.=+*#@@@@@@@@@@@@-.    ..+%#%#@%#%++%@#+-:...:=@@+##+**=+#%=:*-*#+#=%-::.........=::");
        screen.newTextGraphics().putString(0, 20, "   ..==+++@@@@@@@@@@@#:=+++@@@@@.    .:==++@@@@@*@@@@@.  .:+@@@@@@@@@@+#@@@@+:-==+:=++*@@=.=+*#@@@@=....=@@=.   ..-@@-:*+..:+@@=:. ...=#*@@++##%%#*#=:-+-*%*%#%++##*:......=:-");
        screen.newTextGraphics().putString(0, 21, "   ..==+++@@@@*=+*@@@@@==++@@@@@-.. .:-=+++@@@@@*@@@@@....:=++%@@@@@+++%@@@@+.:--===++*@@+:=+*#@@@@+.....=#:......=@-.-*...:@%+....:-#@#==+++*#####**#########+===*##=:...:=--");
        screen.newTextGraphics().putString(0, 22, "   .:==+++@@@@*.=++@@@@@==+%@@@@*...:===++*@@@@*+@@@@@+..:-=++*@@@@#=+*#@@@@+.::-===++#@@*:=+*#@@@@%*-..:-===-....*-..#:...=@*+..:+@@@@%%%+-::.....:+####%#-:::-*%###+:...:=--");
        screen.newTextGraphics().putString(0, 23, " ...:==+++@@@@*.:=+#@@@@%-++@@@@@*=====+++@@@@:.=*@@@@@#====+++@@@@#.-+#@@@@@=====++++@@@*+=**#@@@@@#+===++++@%..:#:.-+....:@#*-*@@@*:...:-=++*##**++==*#+**#*+=::::%:....--::");
        screen.newTextGraphics().putString(0, 24, " ...-==++*@@@@*...-+%@@@@@==#@@@@@@*++++*@@@%.....+@@@@@@%++++@@@@@@*=+#@@@@@@#+++++#@@@%:+=*+#@@@@@+++++++*@@*..-*:.#-.. ..*@#==*@#-:..............:=#%#+:........-#.....--::");
        screen.newTextGraphics().putString(0, 25, "   ..:==*@@@@@@#=...-%@@@@@@+.+@@@@@@@@@@@#...   . .*@@@@@@@@@@@%*******#%@@@@@@@@@@@@#....=+#@@@@@@@@@@@@@@@@=..=%+*@#:.. ..-#@@@-.:*#+++=---:.......:#-:...:-=++%#::::--==--");
        screen.newTextGraphics().putString(0, 26, "      .:==----==-.....:#@*:......-*%@%*-..  .     ....:=*%@%*+.........:-::==*%@@%**:...   .:==-------------=-...:%*-:-#*:.....:+*..:#+.........:-+#%##%#%+-::..::*#+=======-:");
        screen.newTextGraphics().putString(0, 27, "                      .....      ......           .....:::::=..........::::=....::-+:..    ...                 ..+%=:....+#*-::-*:..+%:.        ..-#=%=#::..:-==*+::-%+==-=--:");
        screen.newTextGraphics().putString(0, 28, "                                                 .....:::::=....::-------::=....:-:+:..       ...             ..-@%*#%+:::::=#@@=..-@%-...     ...=+=*:*..:%#%%=.....=*===-=--");
        screen.newTextGraphics().putString(0, 29, "                                                 ....:::::=:...:::-=+=+=-::=....:::==...                 ......:#*=#*+=--+%@@@#-::=%%@@*:..    ...*:*::#::-#:::+=....:*+====--");
        screen.newTextGraphics().putString(0, 30, "                                                .....:::::=:...::--==-=+=-==.....::-=:...........:::::::::--::-#=.....:-+*@++#@%+##==#@*:.     ..:#-*--*-=##%%=+=.....:%====--");
        screen.newTextGraphics().putString(0, 31, "               (x) Новая игра                    .....::::=:::-====+=-=+==+-.....::-=------------=----------==**:..........:+%@@@@@%%-:..      ..=+=#######*##%#+.....:-%===--");
        if(controller.isCanLoadOldSession()) {
            screen.newTextGraphics().putString(0, 32, "               (s) Загрузить игру                .....::::=============+==+-.....:--=-----------------------==%*::#:....  ..=@%@@@@@=...       ..*:===###########-...:=+#++===");
        } else {
            screen.newTextGraphics().putString(0, 32, "                                                 .....::::=============+==+-.....:--=-----------------------==%*::#:....  ..=@%@@@@@=...       ..*:===###########-...:=+#++===");
        }
        screen.newTextGraphics().putString(0, 33, "               (y) Статистика прохождений         ....:::--+=========-=+==+:......:-===--------------------==%*::-%-......-#+%@+%@@%#-..      ...*:=-:=##+%%%####+:..-=-==+=--");
        screen.newTextGraphics().putString(0, 34, "                                                  .....:::-==========-=====:......:-===------------------==+%+:..:=#=:..-*+#@*#@*%@@*@-.      ..-=:=::+##+#+***##*==**=--:....");
        screen.newTextGraphics().putString(0, 35, "               (q) Выйти                          .....:::--=========-==+==:......:-===-------------------+#=:....:#@@+#+#@+**:=@@*@+@-.      ..---*==####%%%####%#%++---.....");
        screen.newTextGraphics().putString(0, 36, "                                                   .....:::-=========--=++=:......:-===------------------=#+:....-*#%#*%@+#%:..:%@*==-:....   ..=--%#######*#*##=:-*+=--:.....");
        screen.newTextGraphics().putString(0, 37, "                                                   .....:::--+======----=+-........--=======------------=*#::::-**@@+#@*%#**:...=#+*#%#*-::....:*-+-.:+*%#+==##=:=+---:.......");
        screen.newTextGraphics().putString(0, 38, "                                                    .....::--=+====-:::............:-=+===+===--------=+%#:.-**+%@*#@++#%-:=#=..=*:....:=*%##**##*#:..=::*%###=:=+--:.........");
        screen.newTextGraphics().putString(0, 39, "                                                    ......:---=====:...............:-==+====+==---==%@%@%=:-%*@@#@@+*+::-%:..*#--*:. .......::=####-.:+:.:-%#=--+---.........:");
        screen.newTextGraphics().putString(0, 40, "                                                 ......::..:---====:...............:-=+=:.:-=+====%#===%*@*%@@@@@#*#:....-#-..:%=#:..       ...+#+%-:-*-:-=%#*##*=--:.......:=");

        screen.refresh();
    }

    public void displayAttempt(ArrayList<String> arrayList) throws IOException {
        screen.clear();
        screen.newTextGraphics().putString(2, 0, "| Имя            | Уровень | Золото  | Успешные удары | Врагов побеждено | Шагов пройдено |");

        for (int i = 0; i < arrayList.size(); i += 2) {
            screen.newTextGraphics().putString(2, i + 2, "| " + arrayList.get(i));
            screen.newTextGraphics().putString(19, i + 2, arrayList.get(i + 1));
        }
        screen.refresh();

    }


    public void resetController(Controller controller) {
        this.controller = controller;
        this.view = new FieldView(controller.getSession().getLevel());
    }

    /**
     * Отображение поля
     */
    private void displayField() {
        String mapElement;
        TextColor.ANSI elementColor;
        String[][] map = view.domainMapToView();
        TextColor.ANSI[][] colors = view.getColors();

        for (int i = 0; i < FIELD_HEIGHT; i++) {
            for (int j = 0; j < FIELD_WIDTH; j++) {
                if (controller.getSession().getLevel().getVisibility()[i][j]) {
                    mapElement = map[i][j];
                    elementColor = colors[i][j];
                    screen.newTextGraphics().setForegroundColor(elementColor).putString(j, i, mapElement);
                }
            }
        }
    }

    /**
     * Отображение информации о ходе игры на панели справа от поля
     */
    public void displayInfo() {
        int n = 3;
        screen.newTextGraphics().putString(FIELD_WIDTH, 0,
                "Играет " + controller.getSession().getCharacter().getName());
        screen.newTextGraphics().putString(FIELD_WIDTH, 1,
                "Уровень " + controller.getSession().getLevel().getIndex());

        for (String message : controller.getMessages()) {
            screen.newTextGraphics().putString(FIELD_WIDTH, n, message);
            n++;
        }

        screen.newTextGraphics().putString(FIELD_WIDTH, 20, "    'h' - Взять оружие");
        screen.newTextGraphics().putString(FIELD_WIDTH, 21, "    'j' - Еда (восполнить здоровья)");
        screen.newTextGraphics().putString(FIELD_WIDTH, 22, "    'k' - Выпить зелье");
        screen.newTextGraphics().putString(FIELD_WIDTH, 23, "    'e' - Прочитать свиток");

        screen.newTextGraphics().putString(FIELD_WIDTH, 25, "    'q' - Выйти в главное меню");
    }

    /**
     * Отображение поражения
     */
    public void displayDefeat() {
        screen.clear();
        screen.newTextGraphics().putString(0, 5, "        :%@@@@@@@@#=        -%@@@@@@@@@@@     .=====%@@@%=====.         .*@@@@@@@@@@@+           =%@@@@@@@@*.     +@.      @+         +@@@@@@@@@@@#      .+@@@@@@@@@@@#       ");
        screen.newTextGraphics().putString(0, 6, "      +@@@*      *@@@:    +@@@=      #@@@    @@@@@@@@@@@@@@@@@@@      .@@@@      -@@@+         *@@@-      @@@@  %@@@.      @@@%     @@@@       @@@#     @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 7, "      +@@@*      *@@%.    +@@@=      #@@@  *@@@:    +@@@=    -@@@#    .@@@@      -@@%-         *@@@-      @@@@  %@@@.      @@@%     @@@@       @@@+     @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 8, "      +@@@*      **:      +@@@=      #@@@  *@@@:    =@@@=    -@@@#    .@@@@      -#:           *@@@-      @@@@  %@@@.      @@@%     @@@@       %-       @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 9, "      +@@@*               +@@@=      #@@@  *@@@:    +@@@=    -@@@#    .@@@@                    *@@@-      @@@@  %@@@.      @@@%     @@@@                @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 10, "     %@@@@*               +@@@=      #@@@  *@@@:    =@@@=    -@@@#   *@@@@@@@@@=               *@@@-      @@@@  %@@@.      @@@%   =@@@@@@@@@*         *@@@@@@@@@@@@@@.        ");
        screen.newTextGraphics().putString(0, 11, "    --%@@@* -@@@@@=     *@@@@@@@@@@@@@@@@  *@@@:    =@@@=    -@@@#  --*@@@@+---                *@@@-      @@@@  %@@@.      @@@%  --+@@@@*---.        --+@@@@+------.          ");
        screen.newTextGraphics().putString(0, 12, "      +@@@*      #@@#     *@@@*      %@@@  *@@@:    =@@@=    -@@@#    .@@@@      .:            *@@@-      @@@@  %@@@.      @@@%     @@@@       =     **#@@@@#*********=       ");
        screen.newTextGraphics().putString(0, 13, "      +@@@*      *@@@:    +@@@=      #@@@  *@@@:    =@@@=    -@@@#    .@@@@      -@@           *@@@-      @@@@  %@@@.      @@@%     @@@@       @@:    *@@@@@@@@@@@@@@@#       ");
        screen.newTextGraphics().putString(0, 14, "      +@@@*      *@@@:    +@@@=      #@@@  *@@@:    =@@@=    -@@@#    .@@@@      -@@@+         *@@@-      @@@@  %@@@.      @@@%     @@@@       @@@#     @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 15, "      +@@@%.     %@@=     +@@@=      #@%=   *@@:    +@@@=    -@@*.    .@@@@-     *@@@+          *@@*     -@@%-  :*@@+     =@@#.     @@@@=     =@@@#     @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 16, "      +@@@@@@@@@@@-       +@@@=      #.       *:    =@@@=    -#       .@@@@@@@@@@@@@@+            *@@@@@@@@.       %@@@@@@@%        @@@@@@@@@@@@@@#     @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 17, "                                                                                                                                                        @@@%      :@@@#       ");
        screen.newTextGraphics().putString(0, 18, "                                                                                                                                                        ---:       ---.       ");
    }

    /**
     * Отображение победы
     */
    public void displayVictory() {
        screen.clear();
        screen.newTextGraphics().putString(5, 5, "       %.     ++       @      %@@@@@@@@@@-       @@@#          #@@@@@@@*          @@@@@@@@@@@   #@#                ");
        screen.newTextGraphics().putString(5, 6, "     =@@.     +@@:  .*@@    =@@*....:#@@@- .....-@@@@:...    =@@*....:#@@-     .#@@=....-@@@@  @@@#    -%.         ");
        screen.newTextGraphics().putString(5, 7, "    *@@@.     +@@@- @@@@   *@@@.     +@@@-  :@@@@@@@@@@@@@+ +@@@-     =@@@=    @@@@      @@@@  @@@#    -@@%-       ");
        screen.newTextGraphics().putString(5, 8, "    *@@@.     +@@@- @@@@#  *@@@.     +%:        =@@@@--=@@* +@@@-     =@@@=    @@@%      @@@@  @@@%    *@@@=       ");
        screen.newTextGraphics().putString(5, 9, "    *@@@.     +@@@- @@@@#  *@@@.                 @@@#    =* +@@@-     =@@@=    @@@@      @@@@  @@@@@@@@@@@@=       ");
        screen.newTextGraphics().putString(5, 10, "    *@@@.     +@@@- @@@@#  *@@@.                 @@@#       +@@@-     =@@@=   @@@@@@@@@@@@@*           -@@@=       ");
        screen.newTextGraphics().putString(5, 11, "    *@@@.     +@@@- @@@@#  *@@@.                 @@@#       +@@@-     =@@@=  .:@@@@-......     .%@#    -@@@=       ");
        screen.newTextGraphics().putString(5, 12, "    *@@@.     +@@@- @@@@   *@@@.     ++          @@@#       +@@@-     =@@@= %@@@@@@@@@@@@@@@@  @@@#    -@@@=       ");
        screen.newTextGraphics().putString(5, 13, "    *@@@.     +@@@- @@@@   *@@@.     +@%         @@@#       +@@@-     =@@@=   %@@@@%#####@@@@  @@@#    -@@@=       ");
        screen.newTextGraphics().putString(5, 14, "    *@@@.     +@@@- @@@@   *@@@.     +@@@-       @@@#       +@@@-     =@@@=    @@@%      @@@@  @@@#    -@@@=       ");
        screen.newTextGraphics().putString(5, 15, "      @@@@@@@@@@#   @@*    *@@@@@@@@@@@#         @@@@@@*      @@@@@@@@@@#      @@@%      @@@@   +@@@@@@@@%         ");
        screen.newTextGraphics().putString(5, 16, "                                                                               @@@@      @@@@                      ");
        screen.newTextGraphics().putString(5, 17, "                                                                               @@@%      @@@@                      ");
    }

    public void displayExitFromCurrentGame() throws IOException {
        screen.clear();
        screen.newTextGraphics().putString(5, 5, "(q) Выйти в главное меню с сохранением");
        screen.refresh();
    }

    /**
     * Отображение статистики после победы или поражения
     */
    public void displayStatistics() throws IOException {
        screen.newTextGraphics().putString(5, 20,
                "Игрок: " + controller.getCharacter().getStatistics().getName());
        screen.newTextGraphics().putString(5, 22,
                "Собрано сокровищ: на " + controller.getCharacter().getStatistics().getGold() + " золотых");
        screen.newTextGraphics().putString(5, 23,
                "Достигнутый уровень: " + controller.getCharacter().getStatistics().getLevelAchieved());
        screen.newTextGraphics().putString(5, 24,
                "Побеждено противников: " + controller.getCharacter().getStatistics().getEnemiesDefeated());
        screen.newTextGraphics().putString(5, 25,
                "Съедено еды: " + controller.getCharacter().getStatistics().getFoodEaten());
        screen.newTextGraphics().putString(5, 26,
                "Выпито эликсиров: " + controller.getCharacter().getStatistics().getPotionsConsumed());
        screen.newTextGraphics().putString(5, 27,
                "Прочитано свитков: " + controller.getCharacter().getStatistics().getReadScrolls());
        screen.newTextGraphics().putString(5, 28,
                "Успешные атаки: " + controller.getCharacter().getStatistics().getSuccessHits());
        screen.newTextGraphics().putString(5, 29,
                "Пропущенные удары: " + controller.getCharacter().getStatistics().getHitsMissed());
        screen.newTextGraphics().putString(5, 30,
                "Пройдено шагов: " + controller.getCharacter().getStatistics().getStepsTaken());

        screen.newTextGraphics().putString(5, 32, "(q) Выход в главное меню");
        screen.refresh();
    }

    /**
     * Отображение статуса игрока (характеристики)
     */
    public void displayStatus() {
        screen.newTextGraphics().putString
                (2, FIELD_HEIGHT + 1, controller.getCharacter().toString());
    }

}
