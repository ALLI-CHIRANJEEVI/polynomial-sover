import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.math.BigInteger;
import java.util.*;

public class PolynomialSolverBig {

    static class Root {
        BigInteger x;
        BigInteger y;

        Root(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }

        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }

    public static void main(String[] args) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(new File("input.json"));

            // Step 1: Read 'n' and 'k'
            int n = rootNode.get("keys").get("n").asInt();
            int k = rootNode.get("keys").get("k").asInt();

            System.out.println("n = " + n + ", k = " + k);

            // Step 2: Decode roots
            List<Root> roots = new ArrayList<>();

            Iterator<String> fieldNames = rootNode.fieldNames();
            while (fieldNames.hasNext()) {
                String key = fieldNames.next();
                if (key.equals("keys")) continue;

                BigInteger x = new BigInteger(key);
                JsonNode obj = rootNode.get(key);
                int base = Integer.parseInt(obj.get("base").asText());
                String valueStr = obj.get("value").asText();
                BigInteger y = new BigInteger(valueStr, base); // Decode

                roots.add(new Root(x, y));
            }

            // Show decoded roots
            System.out.println("Decoded Roots:");
            for (Root r : roots) {
                System.out.println("  " + r);
            }

            if (roots.size() < k) {
                System.out.println("Insufficient roots to solve polynomial.");
                return;
            }

            // Use first k roots
            List<Root> selected = roots.subList(0, k);
            BigInteger secret = lagrangeInterpolation(selected, BigInteger.ZERO);
            System.out.println("\nSecret (C) = " + secret);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Lagrange interpolation at x = xVal (typically 0)
    public static BigInteger lagrangeInterpolation(List<Root> points, BigInteger xVal) {
        BigInteger result = BigInteger.ZERO;
        int k = points.size();

        for (int i = 0; i < k; i++) {
            BigInteger term = points.get(i).y;
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (j != i) {
                    BigInteger xi = points.get(i).x;
                    BigInteger xj = points.get(j).x;

                    numerator = numerator.multiply(xVal.subtract(xj));
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }

            // Multiply term by (numerator / denominator)
            BigInteger fraction = term.multiply(numerator).divide(denominator); // assuming denominator divides numerator
            result = result.add(fraction);
        }

        return result;
    }
}
