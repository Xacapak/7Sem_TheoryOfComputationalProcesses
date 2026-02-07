package Zabgu;

import java.util.*;

public class PetriNet {

    private Set<String> places;                                 // Множество позиций P
    private Set<String> transitions;                            // Множество переходов T

    private Map<String, List<String>> inputFunction;            // Входные функции I(t)
    private Map<String, List<String>> outputFunction;           // Выходные функции O(t)

    private Map<String, List<String>> extendedInputFunction;    // Входные расширенные функции I(p)
    private Map<String, List<String>> extendedOutputFunction;   // Выходные расширенные функции O(p)

    private int[][] incidenceMatrix;                            // Матрица инцидентности

    public PetriNet(){
        places = new HashSet<>();
        transitions = new HashSet<>();
        inputFunction = new HashMap<>();
        outputFunction = new HashMap<>();
        extendedInputFunction = new HashMap<>();
        extendedOutputFunction = new HashMap<>();
    }

    public void initializationPetriNet(){

        places.add("P1");
        places.add("P2");
        places.add("P3");
        places.add("P4");
        places.add("P5");

        transitions.add("t1");
        transitions.add("t2");
        transitions.add("t3");

        inputFunction.put("t1", new ArrayList<>(Arrays.asList("P1", "P5")));
        inputFunction.put("t2", new ArrayList<>(Arrays.asList("P1", "P4", "P4")));
        inputFunction.put("t3", new ArrayList<>(Arrays.asList("P2", "P3")));

        outputFunction.put("t1", new ArrayList<>(Arrays.asList("P2", "P3")));
        outputFunction.put("t2", new ArrayList<>(Arrays.asList("P2")));
        outputFunction.put("t3", new ArrayList<>(Arrays.asList("P4", "P5")));

        for (String place : places){
            extendedInputFunction.put(place, new ArrayList<>());
            extendedOutputFunction.put(place, new ArrayList<>());
        }
    }

    public void printPetriNet(){

        System.out.println("Позиции P: " + getSortedList(places));
        System.out.println("Переходы T: " + getSortedList(transitions));

        System.out.println("Входные функции I(t):");
        for (String t : getSortedList(transitions)){
            List<String> inputs = inputFunction.get(t);
            if (inputs != null){
                System.out.printf("I(%s) = %s\n", t, inputs);
            }
        }

        System.out.println("Выходные функции O(t):");
        for (String t : getSortedList(transitions)){
            List<String> outputs  = outputFunction.get(t);
            if (outputs  != null){
                System.out.printf("O(%s) = %s\n", t, outputs );
            }
        }
    }

    public void printExtendedFunctions() {
        // Входная и выходная расширенная функция.
        System.out.println("\nВходная и выходная расширенная функция");
        for (String place : getSortedList(places)){
            List<String> iPlace = extendedInputFunction.get(place);
            List<String> oPlace = extendedOutputFunction.get(place);

            Map<String, Integer> iPlaceWeights = countWeights(iPlace);
            Map<String, Integer> oPlaceWeights = countWeights(oPlace);

            System.out.println();
            System.out.printf("O(%s) = %s", place, formatWithWeights(iPlaceWeights));
            System.out.printf(" I(%s) = %s", place, formatWithWeights(oPlaceWeights));
        }
    }


    public void calculationExtendedFunction(){

        for (String transition : getSortedList(transitions)){
            List<String> inputs = inputFunction.get(transition);
            if (inputs != null){
                for (String place : inputs){
                    extendedInputFunction.get(place).add(transition);
                }
            }
        }

        for (String transition : getSortedList(transitions)){
            List<String> outputs  = outputFunction.get(transition);
            if (outputs  != null){
                for (String place : outputs ){
                    extendedOutputFunction.get(place).add(transition);
                }
            }
        }
        printExtendedFunctions();

    }

    private List<String> getSortedList(Set<String> set){
        List<String> list = new ArrayList<>(set);
        Collections.sort(list);
        return list;
    }

    private Map<String, Integer> countWeights(List<String> list){
        Map<String, Integer> counts = new HashMap<>();
        for (String item : list){
            counts.put(item, counts.getOrDefault(item, 0) + 1);
        }
        return counts;
    }

    private String formatWithWeights(Map<String, Integer> map){
        if (map.isEmpty()){
            return "Ø";
        }
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : map.entrySet()){
            if (entry.getValue() == 1){
                parts.add(entry.getKey());
            } else {
//                parts.add(entry.getKey() + " (вес: " + entry.getValue() + ")");
                parts.add(entry.getKey() + ", " + entry.getKey());
            }
        }
        return "{" + String.join(", ", parts) + "}";
    }

    public  void buildIncidenceMatrix(){
        int rows = places.size();                  // строки = позиции
        int cols = transitions.size();             // столбцы = переходы
        incidenceMatrix = new int[rows][cols];

        List<String> sortedPlaces = new ArrayList<>(places);
        List<String> sortedTransitions = new ArrayList<>(transitions);
        Collections.sort(sortedPlaces);
        Collections.sort(sortedTransitions);


        for (int i = 0; i < rows; i++){
            String place = sortedPlaces.get(i);
            for (int j = 0; j < cols; j++){
                String transition = sortedTransitions.get(j);

                List<String> inputs = inputFunction.get(transition);
                int inputCount = 0;
                if (inputs != null){
                    for (String inputPlace : inputs){
                        if (inputPlace.equals(place)){
                            inputCount--;
                        }
                    }
                }

                List<String> outputs = outputFunction.get(transition);
                int outputCount = 0;
                if (outputs != null){
                    for (String outputPlace : outputs){
                        if (outputPlace.equals(place)){
                            outputCount++;
                        }
                    }
                }

                incidenceMatrix[i][j] = inputCount + outputCount;

            }
        }

        printMatrix(sortedPlaces, sortedTransitions);
    }

    private void printMatrix(List<String> rowLabels, List<String> collabels){
        System.out.println("\nМатрица инцидентности");

        for (String transition : collabels){
            System.out.printf("%4s ", transition);
        }
        System.out.println();

        for (int i = 0; i < rowLabels.size(); i++){
            System.out.printf("%4s:", rowLabels.get(i));

            for (int j = 0; j < collabels.size(); j++){
                System.out.printf("%4d", incidenceMatrix[i][j]);
            }
            System.out.println();
        }
    }
}