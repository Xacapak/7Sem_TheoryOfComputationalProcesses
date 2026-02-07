package Zabgu;

import java.util.function.DoubleConsumer;

/*
 * Класс отвечает за решение и реализацию функции "Сортировка пузырьком"
 * с поддержкой многопоточных вычислений
 */
public class CalculationsMultipleStreams {

    private int arraySize;
    private int countStream;
    private long executionTime;
    private volatile boolean stop;
    private DoubleConsumer progressCallback;

    public CalculationsMultipleStreams(int size, int countStream, DoubleConsumer progressCallback) {
        this.arraySize = size > 0 ? size : 1000;
        this.countStream = countStream > 0 ? countStream : 1;
        this.progressCallback = progressCallback;
        this.stop = false;
    }

    // Основной метод запуска вычислений
    public void run() {
        stop = false;
        executionTime = 0;
        long startTime = System.currentTimeMillis();

        // Генерация массива
        int[] array = generateRandomArray(arraySize);

        // Сортировка массива
        bubbleSortMultiThread(array);

        if (!stop) {
            executionTime = System.currentTimeMillis() - startTime;
        }
    }

    // Многопоточная сортировка пузырьком с использованием разделения на потоки
    private void bubbleSortMultiThread(int[] array) {
        int n = array.length;

        // Разделение массива на части для каждого потока
        int[][] segments = splitArray(array, countStream);

        // Создание массива потоков
        Thread[] threads = new Thread[countStream];

        // Создание и запуск каждого потока
        for (int i = 0; i < countStream; i++) {
            final int threadIndex = i;
            final int[] segment = segments[i];

            // Создание потоков
            threads[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    if (stop) return;
                    bubbleSortSegment(segment);

                    // Обновление прогресса
                    if (progressCallback != null) {
                        double progress = (threadIndex + 1.0) / countStream * 0.5;
                        progressCallback.accept(progress);
                    }
                }
            });

            // Запускаем поток
            threads[i].start();
        }

        // Ждем завершения всех потоков
        try {
            for (int i = 0; i < countStream; i++) {
                threads[i].join(); // Ожидание завершения потока
            }
        } catch (InterruptedException e) {
            if (!stop) e.printStackTrace();
        }

        if (stop) {
            return;
        }

        // Собираем отсортированные части обратно в один массив
        mergeSegments(array, segments);

        // Обновляем прогресс до 100%
        if (progressCallback != null && !stop) {
            progressCallback.accept(1.0);
        }
    }

    // Разделение массива на части для потоков
    private int[][] splitArray(int[] array, int numParts) {
        int n = array.length;
        int[][] parts = new int[numParts][];

        // Вычисляем размер каждой части
        int baseSize = n / numParts;  // Базовый размер
        int remainder = n % numParts; // Остаток

        int startIndex = 0;
        for (int i = 0; i < numParts; i++) {
            // Первые remainder частей получают на 1 элемент больше
            int partSize = baseSize + (i < remainder ? 1 : 0);
            parts[i] = new int[partSize];

            // Копируем элементы в часть
            System.arraycopy(array, startIndex, parts[i], 0, partSize);
            startIndex += partSize;
        }

        return parts;
    }

    // Сортировка одной части массива пузырьком
    private void bubbleSortSegment(int[] segment) {
        int n = segment.length;
        for (int i = 0; i < n - 1 && !stop; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (segment[j] > segment[j + 1]) {
                    int temp = segment[j];
                    segment[j] = segment[j + 1];
                    segment[j + 1] = temp;
                }
            }
        }
    }

    // Сборка отсортированных частей в один массив
    private void mergeSegments(int[] result, int[][] segments) {
        int totalSize = 0;
        for (int[] segment : segments) {
            totalSize += segment.length;
        }

        int[] temp = new int[totalSize];
        int[] indices = new int[segments.length];

        // Простой алгоритм слияния: на каждом шаге ищем минимальный элемент
        for (int pos = 0; pos < totalSize && !stop; pos++) {
            int minValue = Integer.MAX_VALUE;
            int minSegment = -1;

            // Ищем минимальный элемент среди всех частей
            for (int i = 0; i < segments.length; i++) {
                if (indices[i] < segments[i].length && segments[i][indices[i]] < minValue) {
                    minValue = segments[i][indices[i]];
                    minSegment = i;
                }
            }

            if (minSegment != -1) {
                temp[pos] = minValue;
                indices[minSegment]++;
            }

            // Обновляем прогресс слияния
            if (progressCallback != null && pos % 1000 == 0) {
                double baseProgress = 0.5; // 50% уже выполнено
                double mergeProgress = (double) pos / totalSize * 0.5;
                progressCallback.accept(baseProgress + mergeProgress);
            }
        }

        // Копируем результат обратно
        System.arraycopy(temp, 0, result, 0, totalSize);
    }


    // Генерация случайного массива
    private int[] generateRandomArray(int size) {
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = (int) (Math.random() * 10000);
        }
        return array;
    }

    // Остановка вычислений
    public void stop() {
        stop = true;
    }

    public boolean isStopped() {
        return stop;
    }

    public long getExecutionTime() {
        return executionTime;
    }

}