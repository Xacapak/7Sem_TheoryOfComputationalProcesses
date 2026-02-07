package Zabgu;

import java.util.function.DoubleConsumer;

/*
* Класс отвечает за решение и реализацию функции "Сортировка пузырьком"
 */
public class CalculationsSeparateThread {

    private int arraySize;
    private long executionTime;
    private volatile boolean stop;
    private DoubleConsumer progressCallback;

    public CalculationsSeparateThread(int size, DoubleConsumer progressCallback) {
        this.arraySize = size > 0 ? size : 1000;
        this.progressCallback = progressCallback;
        this.stop = false;
    }

    public void run() {
        stop = false;
        executionTime = 0;
        long startTime = System.currentTimeMillis();

        // Генерация массива
        int[] array = generateRandomArray(arraySize);

        // Сортировка
        bubbleSortWithProgress(array);

        if (!stop) {
            executionTime = System.currentTimeMillis() - startTime;
        }
    }

    private void bubbleSortWithProgress(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            if (stop) return;

            for (int j = 0; j < n - 1 - i; j++) {
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                }
            }

            // Обновление прогресса после каждой итерации внешнего цикла
            if (progressCallback != null) {
                double progress = (i + 1.0) / (n - 1);
                progressCallback.accept(progress);
            }
        }

        // Проверка прогресса выполнения, должен быть 100
        if (progressCallback != null && !stop) {
            progressCallback.accept(1.0);
        }
    }

    private int[] generateRandomArray(int size) {
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = (int) (Math.random() * 10000);
        }
        return array;
    }

    public void stop() {
        stop = true;
    }

    public boolean isStopped() {
        return stop;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    // Статический метод для вычисления в основном потоке
    public static long calculateInMainThread(int arraySize) {
        long startTime = System.currentTimeMillis();

        int[] array = new int[arraySize];
        for (int i = 0; i < arraySize; i++) {
            array[i] = (int) (Math.random() * 10000);
        }

        bubbleSort(array);

        return System.currentTimeMillis() - startTime;
    }

    private static void bubbleSort(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                }
            }
        }
    }
}