import java.util.Arrays;

public class WeightedEditDistance {

    static int[][] memo;
    static int insertCost, deleteCost, replaceCost;

    // Minimum cost to turn the first lengthFirst letters of first
    // into the first lengthSecond letters of second.
    static int solve(String first, String second, int lengthFirst, int lengthSecond) {
        // TODO
        if (lengthFirst == 0) {
            return lengthSecond * insertCost;
        }
        if (lengthSecond == 0) {
            return lengthFirst * deleteCost;
        }
        if (memo[lengthFirst][lengthSecond] != -1) {
            return memo[lengthFirst][lengthSecond];
        }
        int result;
        if (first.charAt(lengthFirst - 1) == second.charAt(lengthSecond - 1)) {
            result = solve(first, second, lengthFirst - 1, lengthSecond - 1);
        } else {
            int delete = deleteCost + solve(first, second, lengthFirst-1, lengthSecond);
            int insert = insertCost + solve(first, second, lengthFirst, lengthSecond-1);
            int replace = replaceCost + solve(first, second, lengthFirst-1, lengthSecond-1);
            result = Math.min(delete, Math.min(insert, replace));
        }
        memo[lengthFirst][lengthSecond] = result;
        return result;
    }

    static int weightedEditDistance(String first, String second, int insert, int delete, int replace) {
        insertCost = insert;
        deleteCost = delete;
        replaceCost = replace;
        // TODO: set up memo
        memo = new int[first.length() + 1][second.length() + 1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        return solve(first, second, first.length(), second.length());
    }

    public static void main(String[] args) {
        // arguments: first, second, insertCost, deleteCost, replaceCost
        System.out.println(weightedEditDistance("kitten", "sitting", 1, 1, 1)); // 3
        System.out.println(weightedEditDistance("kitten", "sitting", 1, 1, 3)); // 5
        System.out.println(weightedEditDistance("abc", "", 5, 2, 1));           // 6
        System.out.println(weightedEditDistance("", "abc", 5, 2, 1));           // 15
        System.out.println(weightedEditDistance("ab", "ac", 2, 2, 3));          // 3
    }
}