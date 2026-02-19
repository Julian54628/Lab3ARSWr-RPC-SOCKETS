package arsw.demo.rpc;
public class CalculatorServiceImpl implements CalculatorService {
    @Override
    public int add(int a, int b) {
        return a + b;
    }
    @Override
    public int square(int n) {
        return n * n;
    }
}