package ast.python;

import ast.ASTNode;
import java.util.ArrayList;
import java.util.List;

public class PythonFunctionNode extends ASTNode {
    private String functionName;
    private List<String> parameters = new ArrayList<>();
    private List<ASTNode> bodyStatements = new ArrayList<>();

    public PythonFunctionNode(String functionName, int lineNumber) {
        super("FunctionDef", lineNumber);
        this.functionName = functionName;
    }

    public void addParameter(String param) {
        parameters.add(param);
    }

    public void addBodyStatement(ASTNode statement) {
        bodyStatements.add(statement);
    }


    // --- Getters for SemanticAnalyzer ---
    public List<ASTNode> getBodyStatements() { return bodyStatements; }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Function Name: " + functionName);
        System.out.println(indent + "  Parameters: " + parameters);
        System.out.println(indent + "  Body Statements: " + bodyStatements.size());
        for (int i = 0; i < bodyStatements.size(); i++) {
            System.out.println(indent + "    [" + (i + 1) + "]");
            bodyStatements.get(i).print(indent + "      ");
        }
    }

    public String getFunctionName() {
        return functionName;
    }

    public List<String> getParameters() {
        return parameters;
    }
}