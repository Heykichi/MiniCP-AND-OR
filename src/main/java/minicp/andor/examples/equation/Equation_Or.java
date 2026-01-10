package minicp.andor.examples.equation;

import minicp.cp.Factory;
import minicp.engine.core.IntVar;
import minicp.engine.core.Solver;
import minicp.search.DFSearch;
import minicp.search.SearchStatistics;

import java.util.Arrays;
import java.util.stream.Stream;

import static minicp.andor.examples.equation.Equation_And.printSum;
import static minicp.cp.BranchingScheme.firstFail;

/**
 * Solves a system of sum constraints using constraint programming and OR DFS:
 *   X1 + ... + Xn = Y
 *   Z1 + ... + Zn = Y
 */
public class Equation_Or {
    public static void main(String[] args) {
        Solver cp = Factory.makeSolver(false);
        int index = 4; // number of variables per equation
        int domain = 4; // maximum value of the variables
        IntVar[] X = Factory.makeIntVarArray(cp, index, domain);
        IntVar[] Z = Factory.makeIntVarArray(cp, index, domain);
        IntVar Y = Factory.makeIntVar(cp, domain);

        cp.post(Factory.sum(X, Y));
        cp.post(Factory.sum(Z, Y));

        IntVar[] all = Stream.concat(
                Stream.concat(Arrays.stream(X), Arrays.stream(Z)),
                Stream.of(Y)
        ).toArray(IntVar[]::new);

        DFSearch search = Factory.makeDfs(cp, firstFail(all));

        search.onSolution(() -> {
            printSum(X,Y);
            printSum(Z,Y);
            System.out.println();
        });

        long debut = System.nanoTime();
        SearchStatistics stats = search.solve(statistics -> statistics.numberOfSolutions() == 100);
        long fin = System.nanoTime();

        System.out.format("Execution time : %s ms\n", (fin - debut) / 1_000_000);
        System.out.format("Statistics: %s\n", stats);

    }
}
