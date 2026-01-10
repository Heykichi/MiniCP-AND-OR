package minicp.andor.examples.world_coloring;

import minicp.andor.search.DFSearch_And_CS;
import minicp.cp.Factory;
import minicp.engine.core.IntVar;
import minicp.engine.core.Solver;
import minicp.search.SearchStatistics;
import minicp.util.io.InputReader;

import java.util.*;

import static minicp.andor.Scheme.*;

/**
 * AND/OR implementation of the map coloring problem, which uses constraint programming
 * to assign colors to regions on a map such that no two adjacent regions have the same color.
 *
 * Notes:
 * - The visual representation of the map can be achieved through external charting tools.
 * - This implementation uses specific text-based file input and does not include error handling for invalid file formats or contents.
 */
public class MapColoring_And {
    public static void main(String[] args) {
        // Instances:
        // "data/graph_coloring/france"
        // "data/graph_coloring/world"
        String path = "data/graph_coloring/world";

        InputReader reader1 = new InputReader(path+"/names.txt");
        InputReader reader2 = new InputReader(path+"/neighbors.txt");

        // Initializes the instance variables
        Map<String, String> names = new HashMap<>();
        try {
            while (true) {
                String name = reader1.getString();
                String code = reader1.getString();
                names.put(code, name);
            }
        } catch (RuntimeException e) {}
        List<String> index = new ArrayList<>(names.keySet());

        int nColors = 4;
        Solver cp = Factory.makeANDSolver(false);
        IntVar[] vars = Factory.makeIntVarArray(cp, names.size(), nColors);

        // Initializes the instance constraints
        try {
            while (true) {
                String input = reader2.getString();
                String[] neighbors = input.split(",");
                String main = neighbors[0];
                for (String neighbor : neighbors) {
                    if (!Objects.equals(neighbor, main)){
                        cp.post(Factory.allDifferent(new IntVar[]{vars[index.indexOf(main)], vars[index.indexOf(neighbor)]}));
                    }
                }
            }
        } catch (RuntimeException e) {}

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

        //DFSearch_And_PS search = Factory.makeAND_Dfs_PS(cp, fiducciaMattheyses(cp,5,true), firstFail());
        DFSearch_And_CS search = Factory.makeAND_Dfs_CS(cp, fiducciaMattheyses(cp,5,true), firstFail());

        search.onSolution(() -> {
            for (int k = 0; k < vars.length; k++) {
                int n = vars[k].min()+1;
                if (vars[k].isFixed()){
                    System.out.println(names.get(index.get(k))+ " " + n);
                }
            }
        });

        // Visual representation
        // https://paintmaps.com/map-charts/293/World-map-chart
        // https://paintmaps.com/map-charts/76/France-Detailed-map-chart
        long debut = System.nanoTime();
        // solve(int solutionsLimit, boolean showSolutions)
        SearchStatistics stats = search.solve(1, false);
        long fin = System.nanoTime();

        System.out.format("Execution time : %s ms\n", (fin - debut) / 1_000_000);
        System.out.format("Statistics: %s\n", stats);
    }
}
