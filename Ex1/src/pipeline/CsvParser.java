package pipeline;

import java.io.*;
import java.util.*;
import model.Person;

public class CsvParser {
    public static List<String[]> parse(String filePath, String delimiter) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = line.split(delimiter);
                rows.add(cols);
            }
        }
        return rows;
    }

    public static List<Person> parsePersons(String filePath, String delimiter) throws IOException {
        List<String[]> rows = parse(filePath, delimiter);
        List<Person> list = new ArrayList<>();
        for (String[] arr : rows) {
            if (arr.length >= 3) {
                try {
                    String name = arr[0];
                    int age = Integer.parseInt(arr[1].trim());
                    String email = arr[2];
                    list.add(new Person(name, age, email));
                } catch (Exception ignored) {}
            }
        }
        return list;
    }
}
