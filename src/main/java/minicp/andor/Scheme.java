/*
 * mini-cp is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License  v3
 * as published by the Free Software Foundation.
 *
 * mini-cp is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY.
 * See the GNU Lesser General Public License  for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with mini-cp. If not, see http://www.gnu.org/licenses/lgpl-3.0.en.html
 *
 * Copyright (c)  2018. by Laurent Michel, Pierre Schaus, Pascal Van Hentenryck
 */

package minicp.andor;

import minicp.cp.Factory;
import minicp.engine.core.IntVar;
import minicp.engine.core.Solver;
import minicp.util.Procedure;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static minicp.andor.FiducciaMattheysesCut.fiducciaMattheysesCut;
import static minicp.cp.BranchingScheme.selectMin;
import static minicp.cp.Factory.equal;
import static minicp.cp.Factory.notEqual;

public class Scheme {
    /**
     * First-Fail strategy.
     * Provides a Function that selects the variable
     * with the smallest domain size greater than one.
     * Then it creates two branches. The left branch
     * assigning the variable to its minimum value.
     * The right branch removing this minimum value from the domain.
     *
     * @return A function that, given a set of {@code IntVar} variables,
     *         returns an array of {@code Procedure} objects representing
     *         the two branches. If the input set is null or empty, or if no variable
     *         satisfies the selection criteria, an empty array is returned.
     */
    public static Function<Set<IntVar>, Procedure[]> firstFail() {
        return (Set<IntVar> Variables) -> {
            if (Variables == null || Variables.isEmpty()){
                return new Procedure[0];
            }
            IntVar xs = selectMin(Variables.toArray(new IntVar[0]),
                    xi -> xi.size() > 1,
                    xi -> xi.size());
            if (xs == null)
                return new Procedure[0];
            else {
                int v = xs.min();
                return new Procedure[]{
                        () -> xs.getSolver().post(equal(xs, v)),
                        () -> xs.getSolver().post(notEqual(xs, v))};
            }
        };
    }

    /**
     * First-Order strategy.
     * Provides a Function that selects the first unfixed variable.
     * Then it creates two branches. The left branch
     * assigning the variable to its minimum value.
     * The right branch removing this minimum value from the domain.
     *
     * @return A function that, given a set of {@code IntVar} variables,
     *         returns an array of {@code Procedure} objects representing
     *         the two branches. If the input set is null or empty, or if no variable
     *         satisfies the selection criteria, an empty array is returned.
     */
    public static Function<Set<IntVar>, Procedure[]> firstOrder() {
        return (Set<IntVar> variables) -> {
            if (variables == null || variables.isEmpty()){
                return new Procedure[0];
            }
            IntVar[] varList = variables.toArray(new IntVar[0]);
            int idx = -1; // index of the first variable that is not fixed
            for (int k = 0; k < varList.length; k++)
                if (varList[k].size() > 1) {
                    idx = k;
                    break;
                }
            if (idx == -1)
                return new Procedure[0];
            else {
                IntVar qi = varList[idx];
                int v = qi.min();
                return new Procedure[]{
                        () -> qi.getSolver().post(Factory.equal(qi, v)),
                        () -> qi.getSolver().post(Factory.notEqual(qi, v))};
            }
        };
    }

    /**
     * Creates a naive tree-building strategy in the form of a {@code Supplier<Branch>}.
     * The strategy first tries to split the constraint graph into independent subgraphs.
     * If such a split is possible, each subgraph becomes a subbranch.
     * If no split is possible, the strategy selects up to {@code fixToSplit}
     * unfixed variables with the highest number of unfixed neighbors and creates a
     * branch to fixes them.
     *
     * @param cp          the solver responsible for managing the constraint graph and solving the problem
     * @param fixToSplit  the number of variables to fix if splitting is not possible
     * @param sizeToFix   the size threshold to no longer create subbranches
     * @return a {@code Supplier<Branch>} that provides the branching strategy.
     *         Returns null if no unfixed variables are available or if no subbranches can be created.
     */
    public static Supplier<Branch> naiveTreeBuilding(Solver cp, int fixToSplit, int sizeToFix){
        return () -> {
            ConstraintGraph graph = cp.getGraphWithStart();
            // check for independent components
            List<SubBranch> subBranches = graph.splitGraph(sizeToFix);
            if (subBranches != null){
                return new Branch(subBranches);
            }

            Set<IntVar> variables = graph.getUnfixedVariables();
            if (variables.isEmpty()) return null;

            // Get the {@code fixToSplit} unfixed variables with the highest number of unfixed neighbors
            Set<IntVar> varSet = variables.stream()
                    .sorted((a, b) -> Integer.compare(graph.getUnfixedNeighbors(b).size(), graph.getUnfixedNeighbors(a).size()))
                    .limit(fixToSplit)
                    .collect(Collectors.toSet());

            return new Branch(varSet);
        };
    }

    public static Supplier<Branch> fiducciaMattheyses(Solver cp, int sizeToFix) {
        return fiducciaMattheyses(cp, sizeToFix, false);
    }

    /**
     * Implements the Fiduccia-Mattheyses heuristic-based tree-building strategy in the form of a {@code Supplier<Branch>}.
     * The method returns a supplier that dynamically provides branches based on the structure of the constraint graph,
     * attempting to fix variables to create potential splits.
     *
     * @param cp          the solver responsible for managing the constraint graph and solving the problem
     * @param sizeToFix   the size threshold to no longer create subbranches
     * @param splitFirst  a flag indicating whether to try splitting the initial graph before applying the main heuristic
     * @return a {@code Supplier<Branch>} that provides the branching strategy.
     *         Returns null if no branches can be generated due to a lack of unfixed variables or other structural issues.
     */
    public static Supplier<Branch> fiducciaMattheyses(Solver cp, int sizeToFix, boolean splitFirst){
        boolean[] firstCall = {splitFirst};
        return () -> {
            // Optional initial attempt to split the graph before applying the FM heuristic
            if (firstCall[0]) {
                firstCall[0] = false;
                ConstraintGraph graph = cp.getGraphWithStart();
                List<SubBranch> b = graph.splitGraph(sizeToFix);
                if (b != null) return new Branch(b);
            }

            // Get the current constraint graph and the unfixed variables
            ConstraintGraph graph = cp.getGraphWithStart();
            Set<IntVar> unFixedVars = graph.getUnfixedVariables();
            if (unFixedVars.isEmpty()) {
                return null;
            }

            // If the remaining problem is small enough, fix all variables directly
            if (unFixedVars.size() <= sizeToFix) {
                return new Branch(unFixedVars);
            }

            // Compute a cut set of variables using the Fiduccia–Mattheyses heuristic
            Set<IntVar> cut = fiducciaMattheysesCut(graph);

            // Remove the cut variables from the graph and check for independent components
            graph.removeNode(cut);
            List<Set<IntVar>> subSet = graph.findConnectedComponents();

            // If the cut creates multiple independent components, creates subbranches
            if (subSet.size() > 1) {
                List<SubBranch> subBranches = new ArrayList<>();
                for (Set<IntVar> s1 : subSet) {
                    // Each subbranch is marked as terminal if it is small enough
                    subBranches.add(new SubBranch(s1,s1.size() <= sizeToFix));
                }
                return new Branch(cut, subBranches);
            }
            return new Branch(cut);

        };
    }
}
