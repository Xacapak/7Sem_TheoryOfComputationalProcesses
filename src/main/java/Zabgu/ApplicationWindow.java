package Zabgu;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/*
 * Класс отвечающий за вывод приложения пользователю (графический интерфейс),
 *   элементы интерфейса инициируются для дальнейшего использования
 */
public class ApplicationWindow extends Application {

    private TextField inputField;
    private Button mainThreadButton;
    private Button separateThreadButton;
    private Button stopButton;
    private ProgressBar progressBar;
    private Label resultLabel;

    private CalculationsSeparateThread calculationsThread;

    // Запуск приложения по команде start
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Задание 2: Вычисления в отдельном потоке");

        VBox root = new VBox(10);
        root.setPadding(new javafx.geometry.Insets(15));

        /////////////////////////////////////////////////////////////////////////////////////////////////////
        ////////////////////----- СОЗДАНИЕ ЭЛЕМЕНТОВ ВЗАИМОДЕЙСТВИЯ С ПОЛЬЗОВАТЕЛЕМ -----////////////////////
        /////////////////////////////////////////////////////////////////////////////////////////////////////

        // Панель для ввода массива
        HBox inputPanel = new HBox(10);
        Label inputLabel = new Label("Размер массива:");
        inputField = new TextField("50000");
        inputField.setPrefWidth(150);
        inputPanel.getChildren().addAll(inputLabel, inputField);

        // Панель кнопок
        HBox buttonPanel = new HBox(10);
        mainThreadButton = new Button("Запуск в основном потоке");
        separateThreadButton = new Button("Запуск в отдельном потоке");
        stopButton = new Button("Остановить");
        stopButton.setDisable(true);
        buttonPanel.getChildren().addAll(mainThreadButton, separateThreadButton, stopButton);

        // Прогресс-бар
        progressBar = new ProgressBar(0);
        progressBar.setVisible(false);
        progressBar.prefWidthProperty().bind(root.widthProperty().subtract(30));

        // Результат
        resultLabel = new Label("Введите размер массива и выберите способ вычислений");
        resultLabel.setStyle("-fx-font-size: 14px;");

        // Компоновка интерфейса
        root.getChildren().addAll(
                new Separator(),
                inputPanel,
                buttonPanel,
                progressBar,
                resultLabel
        );

        // Инициализация кнопок, для выбора действия
        setupEventHandlers();

        Scene scene = new Scene(root, 500, 250);
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> stopCalculations());
        primaryStage.show();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////----- СОЗДАНИЕ ЛОГИКИ РАБОТЫ С КНОПКАМИ ИНТЕРФЕЙСА -----////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////

    // Инициализируем действие для кнопок
    private void setupEventHandlers() {
        mainThreadButton.setOnAction(e -> runInMainThread());
        separateThreadButton.setOnAction(e -> runInSeparateThread());
        stopButton.setOnAction(e -> stopCalculations());
    }

    // Логика работы для кнопки "Запуск в основном потоке"
    private void runInMainThread() {
        try {
            int arraySize = parseArraySize();
            if (arraySize <= 0) return;

            // Сообщение пользователю (ОШИБКА: пользователь не увидит сообщение)
            setUIState(true, false, "Вычисление в основном потоке...");

            // Выполнение в основном потоке
            long executionTime = CalculationsSeparateThread.calculateInMainThread(arraySize);

            resultLabel.setText("Время выполнения: " + executionTime + " мс");
            setUIState(false, false, "");

        } catch (NumberFormatException ex) {
            showError("Ошибка: введите целое положительное число!");
        }
    }

    // Логика работы для кнопки "Запуск в отдельном потоке"
    private void runInSeparateThread() {
        try {
            int arraySize = parseArraySize();
            if (arraySize <= 0) return;

            // Создание и запуск потока вычислений (отдельное запускается поток для вычисления результата выполнения)
            calculationsThread = new CalculationsSeparateThread(arraySize,
                    progress -> Platform.runLater(() -> progressBar.setProgress(progress)));

            setUIState(true, true, "Вычисление в отдельном потоке...");

            // Запуск в фоновом потоке (вызывается неопределенная функция (new Runnable())
            new Thread(() -> {
                calculationsThread.run();

                Platform.runLater(() -> {
                    String note = calculationsThread.isStopped() ? " (остановлено)" : "";
                    long time = calculationsThread.getExecutionTime();

                    resultLabel.setText("Время выполнения: " + time + " мс" + note);
                    setUIState(false, false, "");
                });
            }).start();

        } catch (NumberFormatException ex) {
            showError("Ошибка: введите целое положительное число!");
        }
    }

    private void stopCalculations() {
        if (calculationsThread != null) {
            calculationsThread.stop();
            resultLabel.setText("Останавливаю вычисления...");
        }
    }

    /////////////////////////////////////////////////////////////////
    ////////////////////----- ПРОЧИЕ МЕТОДЫ -----////////////////////
    /////////////////////////////////////////////////////////////////

    // Метод отвечающий за преобразования строки в целое число и за отрицательное число
    private int parseArraySize() throws NumberFormatException {
        int size = Integer.parseInt(inputField.getText());
        if (size <= 0) {
            throw new NumberFormatException("Размер массива не должен быть отрицательным");
        }
        return size;
    }

    // Вывод ошибки пользователю и работа с интерфейсом
    private void showError(String message) {
        resultLabel.setText(message);
        setUIState(false, false, "");
    }

    // Метод отвечающий за работу с интерфейсом
    private void setUIState(boolean calculating, boolean canStop, String message) {
        if (!message.isEmpty()) {
            resultLabel.setText(message);
        }

        progressBar.setVisible(calculating);
        progressBar.setProgress(calculating ? 0 : 0);

        mainThreadButton.setDisable(calculating);
        separateThreadButton.setDisable(calculating);
        inputField.setDisable(calculating);
        stopButton.setDisable(!canStop);
    }

    public static void showGUI() {
        new Thread(Application::launch).start();
    }
}