package ast;

public class FieldNode extends ASTNode {

    private String value;

    public FieldNode(String fieldName, String value, int lineNumber) {
        super(fieldName, lineNumber);
        this.value = value;
    }

    @Override
    public void print(String indent) {
        // طباعة معلومات العقدة بشكل مفصل
        printNodeInfo(indent);
        
        // طباعة القيمة باستخدام التابع المساعد (عقدة ورقة)
        printValue(indent, value);
    }

    public String getValue() {
        return value;
    }
}


