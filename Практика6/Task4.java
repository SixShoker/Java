package JavaW.Practice6;

import java.util.Objects;

public class Task4 {
    public static void main(String[] args) {
        Integer price = null;
        try {
            int unboxed = price;
            System.out.println("не должны дойти сюда: " + unboxed);
        } catch (NullPointerException e) {
            System.out.println("unboxing null Integer -> NPE: " + e.getMessage());
        }

        Integer maybe = null;
        try {
            if (maybe == 42) System.out.println("ветка недостижима");
        } catch (NullPointerException e) {
            System.out.println("сравнение maybe == 42 -> NPE: " + e.getMessage());
        }

        Integer a1 = 127, a2 = 127;
        Integer b1 = 128, b2 = 128;
        System.out.println("Integer(127) == Integer(127): " + (a1 == a2));
        System.out.println("Integer(128) == Integer(128): " + (b1 == b2));
        System.out.println("Integer(128).equals(Integer(128)): " + b1.equals(b2));
        System.out.println("Integer.valueOf(200) == Integer.valueOf(200): " + (Integer.valueOf(200) == Integer.valueOf(200)));
        System.out.println("Boolean.valueOf(true) == Boolean.valueOf(true): " + (Boolean.valueOf(true) == Boolean.valueOf(true)));

        System.out.println("--- исправление явным контрактом ---");
        System.out.println("Objects.equals(b1, b2): " + Objects.equals(b1, b2));
        System.out.println("b1.intValue() == b2.intValue(): " + (b1.intValue() == b2.intValue()));
        System.out.println("b1.equals(b2): " + b1.equals(b2));

        int primitiveA = 128, primitiveB = 128;
        System.out.println("int(128) == 128: " + (primitiveA == primitiveB) + " — примитивы сравниваются значением");
        Integer cached = 127;
        System.out.println("cached == 127 выглядит true (" + (cached == 127) + "), но это случай кэша, а не контракт");

        System.out.println("правило: кэш IntegerCache (-128..127) — деталь реализации, на неё не полагаемся");
        System.out.println("Integer из метода может быть null, поэтому перед unboxing всегда нужна проверка");
    }
}
