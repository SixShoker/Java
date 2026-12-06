package JavaW.Practice5;

import java.util.*;

public class Task4 {
    public static void main(String[] args) {
        Queue<String> waitlist = new ArrayDeque<>();

        waitlist.offer("S1");
        waitlist.offer("S2");
        System.out.println("очередь: " + waitlist);

        String next = waitlist.peek();
        System.out.println("peek (не удаляет): " + next + ", очередь: " + waitlist);

        String served = waitlist.poll();
        System.out.println("poll (удаляет): " + served + ", очередь: " + waitlist);

        String second = waitlist.poll();
        System.out.println("poll (удаляет): " + second + ", очередь: " + waitlist);

        String none = waitlist.poll();
        System.out.println("poll на пустой: " + none);

        System.out.println("--- сравнение add/offer, remove/poll, element/peek ---");

        Queue<String> q = new ArrayDeque<>();
        System.out.println("offer: " + q.offer("A"));
        System.out.println("add:   " + q.add("B"));
        System.out.println("element: " + q.element());
        System.out.println("peek:    " + q.peek());
        System.out.println("remove:  " + q.remove());
        System.out.println("poll:    " + q.poll());

        Queue<String> empty = new ArrayDeque<>();
        System.out.println("poll на пустой:    " + empty.poll());
        System.out.println("peek на пустой:    " + empty.peek());
        try {
            empty.remove();
        } catch (NoSuchElementException e) {
            System.out.println("remove на пустой: NoSuchElementException");
        }
        try {
            empty.element();
        } catch (NoSuchElementException e) {
            System.out.println("element на пустой: NoSuchElementException");
        }
    }
}