package ast;

import java.util.ArrayList;
import java.util.List;

public class ProductNode extends ASTNode {

    private List<FieldNode> fields = new ArrayList<>();

    public ProductNode(int lineNumber) {
        super("Product", lineNumber);
    }

    public void addField(FieldNode field) {
        fields.add(field);
    }

    @Override
    public void print(String indent) {
        // طباعة معلومات العقدة بشكل مفصل
        printNodeInfo(indent);
        
        // طباعة الأبناء باستخدام التابع المساعد
        printChildren(indent, fields, "Fields");
    }

    public List<FieldNode> getFields() {
        return fields;
    }
}


