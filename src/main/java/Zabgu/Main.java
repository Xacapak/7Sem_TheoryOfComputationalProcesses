package Zabgu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean exitProgram = false;

        while (!exitProgram){
            System.out.println("\nТеория вычислительных процессов");
            System.out.println("=".repeat(50));
            System.out.println("1) Сеть Петри");
            System.out.println("2) Вычисления в отдельном потоке");
            System.out.println("3) Несколько потоков");
            System.out.println("4) OpenMP");
            System.out.println("5) Выход из программы");
            System.out.println("=".repeat(50));
            System.out.print("Выберите задание (1-5): ");

            int taskNumber;
            try {
                taskNumber = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("Ошибка ввода! Введите число от 1 до 5.");
                scanner.nextLine();
                continue;
            }

            switch (taskNumber){
                case 1 -> {
                    System.out.println("\nСеть Петри");

                    // Объявление класса PetriNet
                    PetriNet petriNet = new PetriNet();

                    // Инициализация данными по условию
                    petriNet.initializationPetriNet();

                    // Вывод исходной структуры
                    petriNet.printPetriNet();

                    // Построение расширенных функций
                    petriNet.calculationExtendedFunction();

                    // Матрица инцидентности
                    petriNet.buildIncidenceMatrix();

                }
                case 2 -> {
                    System.out.println("\nВычисления в отдельном потоке");

                    ApplicationWindow.showGUI();


                }
                case 3 -> {
                    System.out.println("\nНесколько потоков");

                    ApplicationWindowMultipleStreams.showGUI();
                }
                case 4 -> {
                    System.out.println("\nOpenMP");
                }
                case 5 -> {
                    System.out.println("Выход из программы.");
                    exitProgram = true;
                }
                default -> System.out.println("Некорректный номер задания!\n");
            }
        }
        scanner.close();
    }
}