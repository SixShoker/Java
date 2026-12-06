package JavaW.Practice5;

import java.util.*;

public class Task9 {
    public static void main(String[] args) {
        List<Integer> ints = List.of(1, 2, 3);
        List<Double> doubles = List.of(1.5, 2.5);
        System.out.println("sum(List<Integer>): " + sum(ints));
        System.out.println("sum(List<Double>):  " + sum(doubles));

        List<Number> numbers = new ArrayList<>();
        fill(numbers, 3);
        System.out.println("fill(List<Number>): " + numbers);

        List<Object> objects = new ArrayList<>();
        fill(objects, 2);
        System.out.println("fill(List<Object>): " + objects);

        List<Integer> src = List.of(10, 20, 30);
        List<Number> dst = new ArrayList<>();
        copy(src, dst);
        System.out.println("copy(List<Integer> -> List<Number>): " + dst);
    }

    public static double sum(List<? extends Number> src) {
        double s = 0;
        for (Number n : src) s += n.doubleValue();
        return s;
    }

    public static void fill(List<? super Integer> dst, int n) {
        for (int i = 0; i < n; i++) dst.add(i);
    }

    public static <T> void copy(List<? extends T> src, List<? super T> dst) {
        for (T t : src) dst.add(t);
    }
}