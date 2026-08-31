package ast;

import java.util.ArrayList;
import java.util.List;

public class ProgramNode extends ASTNode {

    private List<ProductNode> products = new ArrayList<>();

    public ProgramNode(int lineNumber) {
        super("Program", lineNumber);
    }

    public void addProduct(ProductNode product) {
        products.add(product);
    }

    @Override
    public void print(String indent) {
        // طباعة معلومات العقدة بشكل مفصل
        printNodeInfo(indent);
        
        // طباعة الأبناء باستخدام التابع المساعد
        printChildren(indent, products, "Products");
    }

    public List<ProductNode> getProducts() {
        return products;
    }
}


