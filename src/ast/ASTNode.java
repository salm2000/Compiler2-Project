package ast;

import java.util.List;

public abstract class ASTNode {

    protected String nodeName;
    protected int lineNumber;

    public ASTNode(String nodeName, int lineNumber) {
        this.nodeName = nodeName;
        this.lineNumber = lineNumber;
    }

    public String getNodeName() {
        return nodeName;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    /**
     * طباعة معلومات العقدة بشكل مفصل ومقروء
     * يطبع: اسم العقدة، رقم السطر، ونوع العقدة
     */
    public void printNodeInfo(String indent) {
        System.out.println(indent + "+- Node: " + nodeName);
        System.out.println(indent + "|  Line: " + lineNumber);
        System.out.println(indent + "|  Type: " + getNodeType());
    }

    /**
     * طباعة معلومات العقدة بشكل بسيط (للتوافق مع الكود القديم)
     */
    public void printNodeInfoSimple(String indent) {
        System.out.println(indent + "Node: " + nodeName + " | Line: " + lineNumber);
    }

    /**
     * الحصول على نوع العقدة (للطباعة)
     */
    protected String getNodeType() {
        return this.getClass().getSimpleName();
    }

    /**
     * طباعة العقدة وأبنائها (يجب تطبيقه في كل عقدة)
     * يجب أن يطبع:
     * 1. معلومات العقدة (اسم، رقم السطر، نوع)
     * 2. معلومات إضافية خاصة بالعقدة (إن وجدت)
     * 3. عدد الأبناء
     * 4. الأبناء (إن وجدوا)
     */
    public abstract void print(String indent);

    /**
     * طباعة الشجرة كاملة بشكل منسق ومقروء
     * يستدعي print() لطباعة جميع العقد وأبنائها
     */
    public void printTree() {
        String separator = createSeparator(80, "=");
        System.out.println("\n" + separator);
        System.out.println("                    ABSTRACT SYNTAX TREE (AST)");
        System.out.println("                    Tree Structure with Node Details");
        System.out.println(separator);
        System.out.println();
        System.out.println("Legend:");
        System.out.println("  +-  Node start");
        System.out.println("  |   Node property");
        System.out.println("  +-  Node end / Leaf node");
        System.out.println();
        System.out.println(createSeparator(80, "-"));
        System.out.println();
        
        // طباعة الشجرة
        print("");
        
        System.out.println();
        System.out.println(createSeparator(80, "-"));
        System.out.println("End of AST");
        System.out.println(separator);
    }

    /**
     * طباعة معلومات العقدة مع الأبناء بشكل منسق
     * تابع مساعد يمكن استخدامه في العقد التي تحتوي على أبناء
     */
    protected void printChildren(String indent, List<? extends ASTNode> children, String childrenLabel) {
        if (children == null || children.isEmpty()) {
            System.out.println(indent + "+- " + childrenLabel + ": None (Leaf Node)");
            return;
        }
        
        System.out.println(indent + "|  " + childrenLabel + " Count: " + children.size());
        System.out.println(indent + "|  " + childrenLabel + ":");
        
        for (int i = 0; i < children.size(); i++) {
            ASTNode child = children.get(i);
            boolean isLast = (i == children.size() - 1);
            
            String childIndent;
            String connector;
            
            if (isLast) {
                connector = "+-";
                childIndent = indent + "   ";
            } else {
                connector = "+-";
                childIndent = indent + "|  ";
            }
            
            System.out.println(indent + "|  " + connector + " [" + (i + 1) + "] " + child.getNodeName());
            child.print(childIndent);
        }
    }

    /**
     * طباعة قيمة العقدة (للعقد الورقية)
     */
    protected void printValue(String indent, Object value) {
        if (value != null) {
            System.out.println(indent + "|  Value: " + value);
        } else {
            System.out.println(indent + "|  Value: null");
        }
        System.out.println(indent + "+- (Leaf Node - No Children)");
    }

    /**
     * إنشاء سلسلة من حرف معين بتكرار محدد
     */
    private String createSeparator(int length, String character) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(character);
        }
        return sb.toString();
    }
}


