import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.json.JSONObject;

public class PolynomialSolver {

    /**
     * Calculates the binomial coefficient C(n, k) using BigInteger for large numbers.
     * C(n, k) = n! / (k! * (n-k)!)
     * @param n The total number of items.
     * @param k The number of items to choose.
     * @return The binomial coefficient as a BigInteger.
     */
    public static BigInteger combinations(int n, int k) {
        if (k < 0 || k > n) {
            return BigInteger.ZERO;
        }
        if (k == 0 || k == n) {
            return BigInteger.ONE;
        }
        if (k > n / 2) {
            k = n - k;
        }
        BigInteger res = BigInteger.ONE;
        for (int i = 1; i <= k; i++) {
            res = res.multiply(BigInteger.valueOf(n - i + 1)).divide(BigInteger.valueOf(i));
        }
        return res;
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java PolynomialSolver <filename.json>");
            return;
        }
        
        String filename = args[0];
        String jsonData = "";
        try {
            // Read JSON data from the external file specified as a command-line argument
            jsonData = Files.readString(Paths.get(filename));
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            return;
        }
        
        // Parse the JSON data
        JSONObject data = new JSONObject(jsonData);
        JSONObject keys = data.getJSONObject("keys");
        int k = keys.getInt("k");

        // Decode the first k roots into decimal BigInteger values
        List<BigInteger> yValues = new ArrayList<>();
        for (int i = 1; i <= k; i++) {
            JSONObject rootData = data.getJSONObject(String.valueOf(i));
            int base = Integer.parseInt(rootData.getString("base"));
            String value = rootData.getString("value");
            BigInteger decimalValue = new BigInteger(value, base);
            yValues.add(decimalValue);
        }

        // Calculate the constant term 'c' using the Lagrange interpolation formula
        BigInteger c = BigInteger.ZERO;
        for (int j = 1; j <= k; j++) {
            BigInteger y_j = yValues.get(j - 1);
            BigInteger comb = combinations(k, j);
            BigInteger term = y_j.multiply(comb);
            
            // Apply the alternating sign
            if ((j - 1) % 2 != 0) {
                term = term.negate();
            }
            
            c = c.add(term);
        }

        // Print the final result
        System.out.println(c);
    }
}
