public class Main {
    public static void main(String[] args) {
        Microbe invalid = new Microbe("", "E.coli", 500, -3.0);
        System.out.println("Invalid input microbe -> " + invalid);
        System.out.println("--------------------------------------------------");

        PetriDish dish = new PetriDish("Astana Lab Dish", 12);

        dish.add(new Microbe("Alikhan", "Lactobacillus", 85, 1.2)); // Сразу сможет разделиться на 1-м тике
        dish.add(new Microbe("Tagir", "E.coli", 60, 1.5));
        dish.add(new Microbe("Erassyl", "E.coli", 40, 2.0));
        dish.add(new Microbe("Nurtaza", "Salmonella", 20, 4.0)); // Большой размер -> быстрый метаболизм (12 за тик), скоро умрет
        dish.add(new Microbe("Molodoy", "Salmonella", 75, 1.0));

        System.out.println("Initial state:");
        dish.printReport();

        for (int i = 1; i <= 8; i++) {
            System.out.println("\n=== Running Tick " + i + " ===");
            // Кормим только первые 3 тика, затем перестаем, чтобы крупные особи погибли от голода
            if (i <= 3) {
                dish.feedAll(15);
            }
            int born = dish.tick();
            System.out.println("Daughters born: " + born);
            dish.printReport();

            if (i == 7) {
                int removed = dish.removeDead();
                System.out.println("Cleaned up dead microbes: " + removed);
            }
        }

        System.out.println("\n=== Final Summary ===");
        System.out.println(dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}