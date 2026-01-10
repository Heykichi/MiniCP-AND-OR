package minicp.andor;

import minicp.engine.core.IntVar;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * The SubBranch class represents a subset of variables within a branch
 * of a search tree, typically used in the context of a constraint solving.
 *
 * It provides constructors to initializing the SubBranch with different combinations of variables and parameters.
 */
public class SubBranch {
    private Set<IntVar> variables;
    private boolean toFix = false;

    public SubBranch(Set<IntVar> variables, boolean toFix) {
        this.variables = variables;
        this.toFix = toFix;
    }

    public SubBranch(IntVar[] varList, boolean toFix) {
        this.variables = new HashSet<>(Arrays.asList(varList));
        this.toFix = toFix;
    }

    public SubBranch(Set<IntVar> variables) {
        this.variables = variables;
    }

    public SubBranch(IntVar[] varList) {
        this.variables = new HashSet<>(Arrays.asList(varList));
    }

    public Set<IntVar> getVariables() {return this.variables;}

    public boolean getToFix() {return this.toFix;}
}