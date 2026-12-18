package newpackage;

import java.util.Scanner;

public class Calculator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите операцию:");
        System.out.println("1. Сложение");
        System.out.println("2. Вычитание");
        System.out.println("3. Умножение");
        System.out.println("4. Деление");
        int operation = scanner.nextInt();

        System.out.println("Введите первое число:");
        int x = scanner.nextInt();
        System.out.println("Введите второе число:");
        int y = scanner.nextInt();

        double answer= 0;
        if (operation == 1)
            answer = x + y;
        else if (operation == 2)
            answer = x - y;
        else if (operation == 3)
            answer = x * y;
        else if (operation == 4)
            answer = (double) x / y;

        System.out.println("Результат = " + answer);
        System.out.println("Степанцов");
    }
}