import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

class Operation {
    private double numOne;
    private double numTwo;
    private String operator;
    private double result;

    public Operation(double numOne, double numTwo, String operator) {
        this.numOne = numOne;
        this.numTwo = numTwo;
        this.operator = operator;
        this.result = calculate();
    }

    public Operation(double numOne, double numTwo, String operator, double result) {
        this.numOne = numOne;
        this.numTwo = numTwo;
        this.operator = operator;
        this.result = result;
    }

    private double calculate() {
        return switch (operator) {
            case "+" -> numOne + numTwo;
            case "-" -> numOne - numTwo;
            case "*" -> numOne * numTwo;
            case "/" -> numTwo != 0 ? numOne / numTwo : Double.NaN;
            default -> Double.NaN;
        };
    }

    public String toJson() {
        return String.format(
                "{ \"numOne\": %.1f, \"numTwo\": %.1f, \"operator\": \"%s\", \"result\": %.1f }",
                numOne, numTwo, operator, result
        );
    }

    public static Operation fromJson(String jsonLine) {
        try {
            jsonLine = jsonLine.trim()
                    .replace("{", "")
                    .replace("}", "")
                    .replace("\"", "");

            String[] parts = jsonLine.split(",");
            double numOne = Double.parseDouble(parts[0].split(":")[1].trim());
            double numTwo = Double.parseDouble(parts[1].split(":")[1].trim());
            String operator = parts[2].split(":")[1].trim();
            double result = Double.parseDouble(parts[3].split(":")[1].trim());

            return new Operation(numOne, numTwo, operator, result);
        } catch (Exception e) {
            System.err.println("Error parsing JSON line: " + jsonLine);
            return null;
        }
    }

    @Override
    public String toString() {
        return numOne + " " + operator + " " + numTwo + " = " + result;
    }
}

class FileHandler {
    public List<Operation> readInputFile(String inputFile) {
        List<Operation> operations = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.trim().split("\\s+");
                    if (parts.length == 3) {
                        double numOne = Double.parseDouble(parts[0]);
                        String operator = parts[1];
                        double numTwo = Double.parseDouble(parts[2]);
                        operations.add(new Operation(numOne, numTwo, operator));
                    }
                } catch (Exception e) {
                    System.err.println("Skipping invalid line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
        }
        return operations;
    }

    public void writeJsonFile(String outputFile, List<Operation> operations) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputFile))) {
            writer.write("[\n");
            for (int i = 0; i < operations.size(); i++) {
                writer.write("  " + operations.get(i).toJson());
                if (i < operations.size() - 1) writer.write(",");
                writer.write("\n");
            }
            writer.write("]");
        } catch (IOException e) {
            System.err.println("Error writing JSON file: " + e.getMessage());
        }
    }

    public List<Operation> readJsonFile(String outputFile) {
        List<Operation> operations = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(outputFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.endsWith(",")) {
                    line = line.substring(0, line.length() - 1).trim();
                }
                if (line.equals("[") || line.equals("]")) {
                    continue;
                }

                if (line.startsWith("{") && line.endsWith("}")) {
                    Operation op = Operation.fromJson(line);
                    if (op != null) operations.add(op);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
        }
        return operations;
    }

}

public class TextFileReader {
    public static void main(String[] args) {
        String inputFile = "C:\\Users\\USER\\IdeaProjects\\Java Intro Console App\\src\\input.txt";
        String outputFile = "C:\\Users\\USER\\IdeaProjects\\Java Intro Console App\\src\\output.json";

        FileHandler fileHandler = new FileHandler();

        List<Operation> operations = fileHandler.readInputFile(inputFile);

        fileHandler.writeJsonFile(outputFile, operations);

        List<Operation> readOperations = fileHandler.readJsonFile(outputFile);

        readOperations.forEach(System.out::println);
    }
}