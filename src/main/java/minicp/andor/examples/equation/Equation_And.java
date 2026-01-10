package minicp.andor.examples.equation;

import minicp.andor.search.DFSearch_And_CS;
import minicp.cp.Factory;
import minicp.engine.core.IntVar;
import minicp.engine.core.Solver;
import minicp.search.SearchStatistics;

import static minicp.andor.Scheme.firstFail;
import static minicp.andor.Scheme.naiveTreeBuilding;

/**
 * Solves a system of sum constraints using constraint programming and AND/OR DFS:
 *   X1 + ... + Xn = Y
 *   Z1 + ... + Zn = Y
 */
public class Equation_And {
    public static void main(String[] args) {
        Solver cp = Factory.makeANDSolver(false);
        int index = 4; // number of variables per equation
        int domain = 4; // maximum value of the variables
        IntVar[] X = Factory.makeIntVarArray(cp, index, domain);
        IntVar[] Z = Factory.makeIntVarArray(cp, index, domain);
        IntVar Y = Factory.makeIntVar(cp, domain);

        cp.post(Factory.sum(X, Y));
        cp.post(Factory.sum(Z, Y));

        /**
         * Define the DFSearch model: complete solution (CS) or partial solution (PS)
         * Define the tree building strategy:
         *  - fiducciaMattheyses(Solver cp, int sizeToFix, boolean splitFirst)
         *  - naiveTreeBuilding(Solver cp, int fixToSplit, int sizeToFix)
         *      sizeToFix: threshold on the number of variables below which we no longer create AND branch
         *      splitFirst: try to create an AND branch first
         *      fixToSplit: number of variables to fix before checking if an AND branch is possible
         *  Define the branching strategy:
         *  - firstFail()
         *  - firstOrder()
         */

        //DFSearch_And_PS search = Factory.makeAND_Dfs_PS(cp, naiveTreeBuilding(cp,1,4),firstFail());
        DFSearch_And_CS search = Factory.makeAND_Dfs_CS(cp, naiveTreeBuilding(cp,1,4),firstFail());

        search.setBranching(firstFail());

        search.onSolution(() -> {
            printSum(X,Y);
            printSum(Z,Y);
            System.out.println();
        });

        long debut = System.nanoTime();
        // solve(int solutionsLimit, boolean showSolutions)
        SearchStatistics stats = search.solve(100,true);
        long fin = System.nanoTime();

        System.out.format("Execution time : %s ms\n", (fin - debut) / 1_000_000);
        System.out.format("Statistics: %s\n", stats);
    }

    /**
     * Prints the sum of an array of {@code IntVar} and a {@code IntVar}
     * in the format `var1 + var2 + ... + varN = sum`.
     *
     * @param vars an array of {@code IntVar}
     * @param sum  an {@code IntVar} element representing the result of the sum.
     */
    public static void printSum(IntVar[] vars, IntVar sum){
        StringBuilder expression = new StringBuilder();
        for (int i = 0; i < vars.length -1; i += 1) {
            expression.append(vars[i]).append(" + ");
        }
        expression.append(vars[vars.length-1]);
        System.out.println(expression.toString() + " = " + sum);
    }
}
