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

package minicp.search;

import minicp.andor.SlicedTable;

import java.util.List;
import java.util.Map;

/**
 * Statistics collected during the
 * execution of
 * {@link DFSearch#solve()} and
 * {@link DFSearch#optimize(Objective)}
 */
public class SearchStatistics {

    private int nFailures = 0;
    private int nNodes = 0;
    private int nSolutions = 0;
    private boolean completed = false;
    private int nAndNodes = 0;
    private List<Map<Integer, Integer>> solutions = null;
    private List<SlicedTable> slicedTables = null;

    public String toString() {
        return "\n\t#choice: " + nNodes
                + "\n\t#fail: " + nFailures
                + "\n\t#sols : " + nSolutions
                + "\n\t#And nodes : " + nAndNodes
                + "\n\tcompleted : " + completed + "\n";
    }

    public void incrFailures() {
        nFailures++;
    }

    public void incrNodes() {
        nNodes++;
    }

    public void incrSolutions() {
        nSolutions++;
    }

    public void incrSolutions(int n) {
        nSolutions += n;
    }

    public void incrAndNodes() {
        nAndNodes ++;
    }

    public void setCompleted() {
        completed = true;
    }

    public int numberOfFailures() {
        return nFailures;
    }

    public int numberOfNodes() {
        return nNodes;
    }

    public int numberOfSolutions() {
        return nSolutions;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setSolutions(List<Map<Integer, Integer>> solutions) {
        this.solutions = solutions;
    }

    public void setSlicedTables(List<SlicedTable> slicedTables) {
        this.slicedTables = slicedTables;
    }

    public List<Map<Integer, Integer>> getSolutions() {
        return solutions;}

    public List<SlicedTable> getSlicedTables() {return
            slicedTables;}
}
