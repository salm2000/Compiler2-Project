package ast.python;

import ast.ASTNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PythonExpressionNode extends ASTNode {
    private String operator;
    private ASTNode left;
    private ASTNode right;
    private String value; // For literals
    private String type; // "binary", "unary", "literal", "identifier", "call", "index", "list"
    /** Function-call arguments (empty for non-call nodes). */
    private List<ASTNode> arguments = Collections.emptyList();

    // Binary expression
    public PythonExpressionNode(String operator, ASTNode left, ASTNode right, int lineNumber) {
        super("Expression", lineNumber);
        this.operator = operator;
        this.left = left;
        this.right = right;
        this.type = "binary";
    }

    // Unary expression
    public PythonExpressionNode(String operator, ASTNode operand, int lineNumber) {
        super("Expression", lineNumber);
        this.operator = operator;
        this.left = operand;
        this.type = "unary";
    }

    // Literal or identifier
    public PythonExpressionNode(String value, String type, int lineNumber) {
        super("Expression", lineNumber);
        this.value = value;
        this.type = type;
    }

    /** Function call: callee name + argument expression nodes. */
    public PythonExpressionNode(String calleeName, List<ASTNode> arguments, int lineNumber) {
        super("Expression", lineNumber);
        this.value = calleeName;
        this.type = "call";
        this.arguments = arguments != null ? new ArrayList<>(arguments) : new ArrayList<>();
    }

    /** Subscript: base[index] */
    public static PythonExpressionNode index(ASTNode base, ASTNode index, int lineNumber) {
        PythonExpressionNode node = new PythonExpressionNode("[", base, index, lineNumber);
        node.type = "index";
        return node;
    }

    /** List literal: [e1, e2, ...] */
    public static PythonExpressionNode listLiteral(List<ASTNode> elements, int lineNumber) {
        PythonExpressionNode node = new PythonExpressionNode(null, "list", lineNumber);
        node.arguments = elements != null ? new ArrayList<>(elements) : new ArrayList<>();
        return node;
    }

    // --- Getters for SemanticAnalyzer ---
    public String getExprType() { return type; }
    public String getOperator() { return operator; }
    public String getValue() { return value; }
    public ASTNode getLeft() { return left; }
    public ASTNode getRight() { return right; }
    public List<ASTNode> getArguments() { return arguments; }

    @Override
    public void print(String indent) {
        printNodeInfo(indent);
        System.out.println(indent + "  Type: " + type);
        if (operator != null) {
            System.out.println(indent + "  Operator: " + operator);
        }
        if (value != null) {
            System.out.println(indent + "  Value: " + value);
        }
        if (left != null) {
            System.out.println(indent + "  Left:");
            left.print(indent + "    ");
        }
        if (right != null) {
            System.out.println(indent + "  Right:");
            right.print(indent + "    ");
        }
        if (!arguments.isEmpty()) {
            System.out.println(indent + "  Arguments:");
            for (int i = 0; i < arguments.size(); i++) {
                System.out.println(indent + "    [" + (i + 1) + "]");
                arguments.get(i).print(indent + "      ");
            }
        }
    }
}