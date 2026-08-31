package ast.python;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class PythonIfNode extends ASTNode {
    private ASTNode condition;
    private List<ASTNode> thenStatements = new ArrayList<>();
    private List<ElifBranch> elifBranches = new ArrayList<>();
    private List<ASTNode> elseStatements = new ArrayList<>();

    public PythonIfNode(ASTNode condition, int lineNumber) {
        super("IfStatement", lineNumber);
        this.condition = condition;
    }

    public void addThenStatement(ASTNode statement) {
        thenStatements.add(statement);
    }

    public void addElifBranch(ASTNode condition, List<ASTNode> statements) {
        elifBranches.add(new ElifBranch(condition, statements));
    }

    public void addElseStatement(ASTNode statement) {
        elseStatements.add(statement);
    }


    // --- Getters for SemanticAnalyzer ---
    public ASTNode getCondition() { return condition; }
    public List<ASTNode> getThenStatements() { return thenStatements; }
    public List<ElifBranch> getElifBranches() { return elifBranches; }
    public List<ASTNode> getElseStatements() { return elseStatements; }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Condition:");
        condition.print(indent + "    ");
        System.out.println(indent + "  Then Statements: " + thenStatements.size());
        for (int i = 0; i < thenStatements.size(); i++) {
            System.out.println(indent + "    [" + (i + 1) + "]");
            thenStatements.get(i).print(indent + "      ");
        }
        if (!elifBranches.isEmpty()) {
            System.out.println(indent + "  Elif Branches: " + elifBranches.size());
            for (int i = 0; i < elifBranches.size(); i++) {
                System.out.println(indent + "    Elif [" + (i + 1) + "]:");
                elifBranches.get(i).condition.print(indent + "      ");
            }
        }
        if (!elseStatements.isEmpty()) {
            System.out.println(indent + "  Else Statements: " + elseStatements.size());
            for (int i = 0; i < elseStatements.size(); i++) {
                System.out.println(indent + "    [" + (i + 1) + "]");
                elseStatements.get(i).print(indent + "      ");
            }
        }
    }

    public static class ElifBranch {
        ASTNode condition;
        List<ASTNode> statements;

        public ElifBranch(ASTNode condition, List<ASTNode> statements) {
            this.condition = condition;
            this.statements = statements;
        }

        public ASTNode getCondition() { return condition; }
        public List<ASTNode> getStatements() { return statements; }
    }
}