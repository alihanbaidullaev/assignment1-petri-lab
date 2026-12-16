public class PetriTests {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    public static void main(String[] args) {
        // --- 1. NORMAL CASES ---
        Microbe m1 = new Microbe("Bob", "E.coli", 90, 2.0);
        check("Normal: constructor sets valid fields", m1.getName().equals("Bob") && m1.getEnergy() == 90);
        check("Normal: metabolism calculates ceil(size * 3)", m1.metabolism() == 6);

        Microbe daughter = m1.divide();
        check("Normal: divide splits energy and sets gen 2",
                daughter != null && m1.getEnergy() == 45 && daughter.getEnergy() == 45
                && daughter.getGeneration() == 2 && daughter.getName().equals("Bob-g2"));

        PetriDish dish = new PetriDish("TestDish", 5);
        dish.add(m1);
        dish.add(daughter);
        check("Normal: dish counts microbes and average energy",
                dish.getCount() == 2 && dish.countAlive() == 2 && dish.averageEnergy() == 45.0);

        // --- 2. BOUNDARY CASES ---
        Microbe mZeroEnergy = new Microbe("Zero", "Bacillus", 0, 0.5);
        check("Boundary: energy 0 and size 0.5 are valid and alive",
                mZeroEnergy.getEnergy() == 0 && mZeroEnergy.getSize() == 0.5 && mZeroEnergy.isAlive());

        mZeroEnergy.live();
        check("Boundary: live() at 0 energy kills microbe",
                !mZeroEnergy.isAlive() && mZeroEnergy.getEnergy() == 0);

        Microbe m80 = new Microbe("Divider", "E.coli", 80, 10.0);
        check("Boundary: energy 80 can divide and max size 10.0 accepted",
                m80.canDivide() && m80.getSize() == 10.0);

        m80.eat(50);
        check("Boundary: energy is capped at 100", m80.getEnergy() == 100);

        m80.eat(Integer.MAX_VALUE);
        check("Boundary: integer overflow prevented in eat()", m80.getEnergy() == 100);

        // --- 3. INVALID CASES ---
        Microbe mInvalid = new Microbe("   ", null, -10, Double.NaN);
        check("Invalid: constructor replaces blank/null/negative/NaN with defaults",
                mInvalid.getName().equals("microbe") && mInvalid.getSpecies().equals("unknown")
                && mInvalid.getEnergy() == 50 && mInvalid.getSize() == 1.0);

        check("Invalid: setName rejects blank string", !mInvalid.setName("  ") && mInvalid.getName().equals("microbe"));
        check("Invalid: setSize rejects out-of-range and NaN", !mInvalid.setSize(10.1) && !mInvalid.setSize(Double.NaN));
        check("Invalid: dead microbe cannot eat", !mZeroEnergy.eat(20));

        PetriDish invalidDish = new PetriDish("", 0);
        check("Invalid: dish replaces blank label and 0 capacity",
                invalidDish.getLabel().equals("dish") && invalidDish.getCapacity() == 10);
        check("Invalid: dish rejects null microbe", !invalidDish.add(null));

        // --- TEST REMOVE DEAD & ORDER ---
        PetriDish cleanupDish = new PetriDish("Cleanup", 5);
        Microbe alive1 = new Microbe("A1", "Sp", 50, 1.0);
        Microbe dead = new Microbe("Dead", "Sp", 0, 1.0);
        dead.live();
        Microbe alive2 = new Microbe("A2", "Sp", 60, 1.0);
        cleanupDish.add(alive1);
        cleanupDish.add(dead);
        cleanupDish.add(alive2);
        int removed = cleanupDish.removeDead();
        check("Cleanup: removeDead shifts elements left without gaps",
                removed == 1 && cleanupDish.getCount() == 2 && cleanupDish.get(1) == alive2 && cleanupDish.get(2) == null);

        System.out.println("\nTOTAL: Passed = " + passed + ", Failed = " + failed);
    }
}