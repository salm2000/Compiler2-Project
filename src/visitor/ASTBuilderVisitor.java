package visitor;

import ast.*;
import antlr.ProductBaseVisitor;
import antlr.ProductParser;
import symbol.SymbolTable;
import symbol.SymbolType;

/**
 * Visitor مسؤول عن تحويل Parse Tree إلى AST
 */
public class ASTBuilderVisitor extends ProductBaseVisitor<ASTNode> {
    private SymbolTable symbolTable;

    public ASTBuilderVisitor() {
        this.symbolTable = new SymbolTable();
    }

    public ASTBuilderVisitor(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    /**
     * program : product+ EOF ;
     */
    @Override
    public ASTNode visitProgram(ProductParser.ProgramContext ctx) {
        // جذر الشجرة
        ProgramNode programNode = new ProgramNode(ctx.getStart().getLine());

        // زيارة كل product
        for (ProductParser.ProductContext productCtx : ctx.product()) {
            ProductNode productNode = (ProductNode) visitProduct(productCtx);
            programNode.addProduct(productNode);
        }
        return programNode;
    }

    /**
     * product : 'product' '{' productField+ '}' ;
     */
    @Override
    public ASTNode visitProduct(ProductParser.ProductContext ctx) {
        ProductNode productNode = new ProductNode(ctx.getStart().getLine());
        // زيارة جميع الحقول
        for (ProductParser.ProductFieldContext fieldCtx : ctx.productField()) {
            FieldNode fieldNode = (FieldNode) visitProductField(fieldCtx);
            productNode.addField(fieldNode);
        }
        return productNode;
    }

    /**
     * productField
     *   : 'name' '=' STRING
     *   | 'price' '=' NUMBER
     *   | 'image' '=' STRING
     *   | 'details' '=' STRING
     *   ;
     */
    @Override
    public ASTNode visitProductField(ProductParser.ProductFieldContext ctx) {
        // اسم الحقل (name / price / image / details)
        String fieldName = ctx.getStart().getText();
        
        // القيمة - يمكن أن تكون STRING أو NUMBER
        String value;
        String dataType;
        if (ctx.STRING() != null) {
            value = ctx.STRING().getText();
            dataType = "String";
        } else if (ctx.NUMBER() != null) {
            value = ctx.NUMBER().getText();
            dataType = "Number";
        } else {
            value = "";
            dataType = "unknown";
        }
        
        // رقم السطر
        int lineNumber = ctx.getStart().getLine();
        
        // إضافة الحقل إلى Symbol Table
        symbolTable.addSymbol(fieldName, SymbolType.VARIABLE, dataType, lineNumber, value);
        
        return new FieldNode(fieldName, value, lineNumber);
    }
}
