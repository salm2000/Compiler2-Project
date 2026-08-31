package ast.python;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class PythonProgramNode extends ASTNode {
    private List<ASTNode> statements = new ArrayList<>();

    public PythonProgramNode(int lineNumber) {
        super("PythonProgram", lineNumber);
    }

    public void addStatement(ASTNode statement) {
        statements.add(statement);
    }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Children Count: " + statements.size());
        if (!statements.isEmpty()) {
            System.out.println(indent + "  Children:");
            for (int i = 0; i < statements.size(); i++) {
                System.out.println(indent + "    [" + (i + 1) + "]");
                statements.get(i).print(indent + "      ");
            }
        }
    }

    public List<ASTNode> getStatements() {
        return statements;
    }
}

