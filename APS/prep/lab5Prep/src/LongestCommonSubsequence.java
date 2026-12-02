import java.util.Arrays;

public class LongestCommonSubsequence {

    static int[][] memo;

    // Length of the longest common subsequence of the first lengthFirst letters
    // of first and the first lengthSecond letters of second.
    static int solve(String first, String second, int lengthFirst, int lengthSecond) {
        // TODO
        if (lengthFirst == 0 || lengthSecond == 0) {
            return 0;
        }
        if (memo[lengthFirst][lengthSecond] != -1) {
            return memo[lengthFirst][lengthSecond];
        }
        int result;
        if (first.charAt(lengthFirst-1) == second.charAt(lengthSecond-1)) {
            result = 1 + solve(first, second, lengthFirst-1, lengthSecond-1);
        } else {
            int deleteFromFirst = solve(first, second, lengthFirst-1, lengthSecond);
            int deleteFromSecond = solve(first, second, lengthFirst, lengthSecond-1);
            result = Math.max(deleteFromFirst, deleteFromSecond);
        }
        memo[lengthFirst][lengthSecond] = result;
        return result;
    }

    static int longestCommonSubsequence(String first, String second) {
        // TODO: set up memo
        memo = new int[first.length() + 1][second.length() + 1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        return solve(first, second, first.length(), second.length());
    }

    public static void main(String[] args) {
        System.out.println(longestCommonSubsequence("abcde", "ace"));   // 3
        System.out.println(longestCommonSubsequence("sea", "eat"));     // 2
        System.out.println(longestCommonSubsequence("abc", "def"));     // 0
        System.out.println(longestCommonSubsequence("abc", "abc"));     // 3
        System.out.println(longestCommonSubsequence("ab", "bc"));       // 1
        System.out.println(longestCommonSubsequence("", "abc"));        // 0
    }
}