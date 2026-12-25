package interpolation;

import java.util.function.DoubleUnaryOperator;

public class LagrangePolynomial implements DoubleUnaryOperator {
    private final double[] nodes;
    private final double[] values;

    public LagrangePolynomial(double[] nodes, double[] values) {
        this.nodes = nodes.clone();
        this.values = values.clone();
    }

    @Override
    public double applyAsDouble(double t) {
        double sum = 0;
        for (int i = 0; i < nodes.length; i++) {
            sum += values[i] * basis(i, t);
        }
        return sum;
    }
    private double basis(int i, double t) {
        double result = 1;
        for (int j = 0; j < nodes.length; j++) {
            if (j != i) {
                result *= (t - nodes[j]) / (nodes[i] - nodes[j]);
            }
        }
        return result;
    }
}
