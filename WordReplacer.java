import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class WordReplacer
{
    public static void main(String[] args)
    {
        // Validate command-line arguments
        if (args.length != 3)
        {
            System.err.println("Usage: java WordReplacer <input text file> <word replacements file> <bst|rbt|hash>");
            System.exit(1);
        }
        String inputTextFile = args[0];
        String wordReplacementsFile = args[1];
        String dataStructure = args[2];
        // Verify file existence
        validateFile(inputTextFile, "input");
        validateFile(wordReplacementsFile, "word replacements");
        // Parse and validate the data structure argument
        MyMap<String, String> wordReplacementMap = getDataStructure(dataStructure);
        // Build the map from the replacement rules file
        buildReplacementMap(wordReplacementsFile, wordReplacementMap);
        // Perform word replacement and output the result
        performReplacement(inputTextFile, wordReplacementMap);
    }
    /**
     * Validates that a file exists and can be opened.
     */
    private static void validateFile(String fileName, String fileType)
    {
        try
        {
            BufferedReader testReader = new BufferedReader(new FileReader(fileName));
        }
        catch (FileNotFoundException e)
        {
            System.err.println("Error: Cannot open file '" + fileName + "' for " + fileType + ".");
            System.exit(1);
        }
    }
    /**
     * Returns the appropriate data structure based on user input.
     */
    private static MyMap<String, String> getDataStructure(String dataStructure)
    {
        switch (dataStructure)
        {
            case "bst":
                return new BSTreeMap<>();
            case "rbt":
                return new RBTreeMap<>();
            case "hash":
                return new MyHashMap<>();
            default:
                System.err.println("Error: Invalid data structure '" + dataStructure + "' received.");
                System.exit(1);
                return null; // Unreachable
        }
    }
    /**
     * Builds the replacement map from the replacement rules file.
     */
    private static void buildReplacementMap(String wordReplacementsFile, MyMap<String, String> map)
    {
        Map<String, Set<String>> graph = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(wordReplacementsFile)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                String[] parts = line.split(" -> ");
                if (parts.length != 2) continue;
                String key = parts[0];
                String value = parts[1];
                if (detectCycle(graph, key, value))
                {
                    System.err.println("Error: Cycle detected when trying to add replacement rule: " + key + " -> " + value);
                    System.exit(1);
                }
                map.put(key, value);
                graph.computeIfAbsent(key, k -> new HashSet<>()).add(value);
            }
        }
        catch (IOException e)
        {
            System.err.println("Error: An I/O error occurred reading '" + wordReplacementsFile + "'.");
            System.exit(1);
        }
    }
    /**
     * Detects if adding a new edge creates a cycle in the graph.
     */
    private static boolean detectCycle(Map<String, Set<String>> graph, String start, String end)
    {
        Set<String> visited = new HashSet<>();
        Stack<String> stack = new Stack<>();
        stack.push(start);
        while (!stack.isEmpty())
        {
            String current = stack.pop();
            if (current.equals(end))
            {
                return true; // Cycle detected
            }
            if (visited.add(current))
            {
                Set<String> neighbors = graph.getOrDefault(current, Collections.emptySet());
                stack.addAll(neighbors);
            }
        }
        return false;
    }
    /**
     * Reads the input text file, replaces words based on the map, and outputs the result.
     */
    private static void performReplacement(String inputTextFile, MyMap<String, String> map)
    {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(inputTextFile)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                StringBuilder processedLine = new StringBuilder();
                int i = 0;
                while (i < line.length())
                {
                    if (Character.isLetter(line.charAt(i)))
                    {
                        int start = i;
                        while (i < line.length() && Character.isLetter(line.charAt(i)))
                        {
                            i++;
                        }
                        String word = line.substring(start, i);
                        String replacement = resolveTransitiveReplacement(map, word);
                        processedLine.append(replacement != null ? replacement : word);
                    }
                    else
                    {
                        // Append non-alphabetic characters as is
                        processedLine.append(line.charAt(i));
                        i++;
                    }
                }
                output.append(processedLine).append("\n");
            }
            System.out.printf("%s\n", output.toString().trim());
        }
        catch (IOException e)
        {
            System.err.println("Error: An I/O error occurred reading '" + inputTextFile + "'.");
            System.exit(1);
        }
    }
    /**
     * Resolves transitive replacements for a given word.
     */
    private static String resolveTransitiveReplacement(MyMap<String, String> map, String word)
    {
        Set<String> visited = new HashSet<>();
        while (map.get(word) != null && !visited.contains(word))
        {
            visited.add(word);
            word = map.get(word);
        }
        return visited.contains(word) ? null : word;
    }
}