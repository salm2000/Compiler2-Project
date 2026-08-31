# شرح كامل: ما تمثله AST وكيف يتم تخزين القيم

## 📋 السيناريو الكامل - خطوة بخطوة

---

## الخطوة 1: الكود المصدري (Input)

```product
product {
  name = "asus"
  price = 800.0
  image = "C:\Users\Omar\Downloads\images.jfif"
  details = "nice"
}
```

**هذا هو الكود الذي يدخله المستخدم**

---

## الخطوة 2: Lexical Analysis (Tokenization) - تحويل إلى Tokens

**ما يحدث:**
- ANTLR Lexer يقرأ الكود حرفاً بحرف
- يحوله إلى **Tokens** (رموز)

**النتيجة:**
```
TOKEN: 'product'     (نوع: KEYWORD)
TOKEN: '{'          (نوع: LBRACE)
TOKEN: 'name'       (نوع: IDENTIFIER)
TOKEN: '='          (نوع: EQUALS)
TOKEN: '"asus"'     (نوع: STRING)
TOKEN: 'price'      (نوع: IDENTIFIER)
TOKEN: '='          (نوع: EQUALS)
TOKEN: '800.0'      (نوع: NUMBER)
... وهكذا
```

**أين يتم ذلك:**
```java
// في Main.java
CharStream cs = CharStreams.fromString(input);
ProductLexer lexer = new ProductLexer(cs);  // ← هنا يحدث Tokenization
CommonTokenStream tokens = new CommonTokenStream(lexer);
```

---

## الخطوة 3: Syntax Analysis (Parsing) - بناء Parse Tree

**ما يحدث:**
- ANTLR Parser يأخذ Tokens
- يبني **Parse Tree** حسب Grammar
- يتحقق من صحة البنية النحوية

**النتيجة - Parse Tree:**
```
(program 
  (product 
    product { 
      (productField name = "asus") 
      (productField price = 800.0) 
      (productField image = "C:\Users\Omar\Downloads\images.jfif") 
      (productField details = "nice") 
    }
  ) 
  <EOF>
)
```

**أين يتم ذلك:**
```java
// في Main.java
ProductParser parser = new ProductParser(tokens);
ParseTree tree = parser.program();  // ← هنا يحدث Parsing
```

**Parse Tree هو:**
- شجرة من عقد ANTLR
- كل عقدة تمثل قاعدة من Grammar
- **لا تحتفظ بالقيم بشكل منظم**

---

## الخطوة 4: AST Construction - بناء AST من Parse Tree

**ما يحدث:**
- **Visitor Pattern** يزور Parse Tree
- يحوله إلى **AST** (عقد مخصصة)
- **هنا يتم تخزين القيم!**

### 4.1 العملية بالتفصيل:

#### أ) زيارة Program (الجذر)

```java
// في ASTBuilderVisitor.java - السطر 16
public ASTNode visitProgram(ProductParser.ProgramContext ctx) {
    // إنشاء عقدة Program (الجذر)
    ProgramNode programNode = new ProgramNode(ctx.getStart().getLine());
    
    // زيارة كل product في Parse Tree
    for (ProductParser.ProductContext productCtx : ctx.product()) {
        ProductNode productNode = (ProductNode) visitProduct(productCtx);
        programNode.addProduct(productNode);  // ← إضافة المنتج
    }
    return programNode;
}
```

**ما يحدث في الذاكرة:**
```java
ProgramNode programNode = new ProgramNode(1);
// programNode يحتوي على:
// - nodeName = "Program"
// - lineNumber = 1
// - products = ArrayList فارغ (سيتم ملؤه)
```

---

#### ب) زيارة Product

```java
// في ASTBuilderVisitor.java - السطر 31
public ASTNode visitProduct(ProductParser.ProductContext ctx) {
    // إنشاء عقدة Product
    ProductNode productNode = new ProductNode(ctx.getStart().getLine());
    
    // زيارة جميع الحقول
    for (ProductParser.ProductFieldContext fieldCtx : ctx.productField()) {
        FieldNode fieldNode = (FieldNode) visitProductField(fieldCtx);
        productNode.addField(fieldNode);  // ← إضافة الحقل
    }
    return productNode;
}
```

**ما يحدث في الذاكرة:**
```java
ProductNode productNode = new ProductNode(1);
// productNode يحتوي على:
// - nodeName = "Product"
// - lineNumber = 1
// - fields = ArrayList فارغ (سيتم ملؤه)
```

---

#### ج) زيارة ProductField (هنا يتم تخزين القيم!)

```java
// في ASTBuilderVisitor.java - السطر 50
public ASTNode visitProductField(ProductParser.ProductFieldContext ctx) {
    // 1. الحصول على اسم الحقل
    String fieldName = ctx.getStart().getText();  // "name" أو "price" أو ...
    
    // 2. الحصول على القيمة
    String value;
    if (ctx.STRING() != null) {
        value = ctx.STRING().getText();  // "asus" أو "nice"
    } else if (ctx.NUMBER() != null) {
        value = ctx.NUMBER().getText();  // "800.0"
    } else {
        value = "";
    }
    
    // 3. إنشاء FieldNode مع القيمة
    int lineNumber = ctx.getStart().getLine();
    return new FieldNode(fieldName, value, lineNumber);
    //                    ↑        ↑      ↑
    //                    اسم      قيمة   سطر
}
```

**ما يحدث في الذاكرة - مثال للحقل الأول:**

```java
// عند معالجة: name = "asus"
FieldNode fieldNode = new FieldNode("name", "asus", 2);
// fieldNode يحتوي على:
// - nodeName = "name"        ← اسم الحقل
// - lineNumber = 2           ← رقم السطر
// - value = "asus"           ← القيمة (مخزنة هنا!)
```

**كود FieldNode:**
```java
// في FieldNode.java
public class FieldNode extends ASTNode {
    private String value;  // ← هنا يتم تخزين القيمة!
    
    public FieldNode(String fieldName, String value, int lineNumber) {
        super(fieldName, lineNumber);
        this.value = value;  // ← تخزين القيمة في المتغير
    }
    
    public String getValue() {
        return value;  // ← يمكن استرجاع القيمة لاحقاً
    }
}
```

---

## الخطوة 5: البنية النهائية في الذاكرة

**بعد اكتمال بناء AST، البنية في الذاكرة تكون:**

```java
ProgramNode programNode
│
├── nodeName = "Program"
├── lineNumber = 1
└── products = ArrayList<ProductNode>
    │
    └── [0] ProductNode productNode
        │
        ├── nodeName = "Product"
        ├── lineNumber = 1
        └── fields = ArrayList<FieldNode>
            │
            ├── [0] FieldNode
            │   ├── nodeName = "name"
            │   ├── lineNumber = 2
            │   └── value = "asus"          ← القيمة مخزنة هنا!
            │
            ├── [1] FieldNode
            │   ├── nodeName = "price"
            │   ├── lineNumber = 3
            │   └── value = "800.0"        ← القيمة مخزنة هنا!
            │
            ├── [2] FieldNode
            │   ├── nodeName = "image"
            │   ├── lineNumber = 4
            │   └── value = "C:\Users\Omar\Downloads\images.jfif"  ← القيمة مخزنة هنا!
            │
            └── [3] FieldNode
                ├── nodeName = "details"
                ├── lineNumber = 5
                └── value = "nice"          ← القيمة مخزنة هنا!
```

---

## الخطوة 6: الطباعة (Printing)

**عند استدعاء `ast.printTree()`:**

```java
// في Main.java
ASTNode ast = visitor.visit(tree);
ast.printTree();  // ← هنا يتم الطباعة
```

**ما يحدث:**

1. **استدعاء `printTree()`** على ProgramNode
2. **طباعة معلومات ProgramNode:**
   ```
   +- Node: Program
   |  Line: 1
   |  Type: ProgramNode
   |  Products Count: 1
   ```

3. **زيارة كل Product:**
   ```
   |  Products:
   |  +- [1] Product
   ```

4. **استدعاء `print()` على ProductNode:**
   ```
   +- Node: Product
   |  Line: 1
   |  Type: ProductNode
   |  Fields Count: 4
   ```

5. **زيارة كل Field:**
   ```
   |  Fields:
   |  +- [1] name
   ```

6. **استدعاء `print()` على FieldNode:**
   ```java
   // في FieldNode.java - السطر 13
   public void print(String indent) {
       printNodeInfo(indent);  // طباعة: Node, Line, Type
       printValue(indent, value);  // ← هنا تطبع القيمة!
       // printValue يستخدم: this.value
   }
   ```
   
   **النتيجة:**
   ```
   +- Node: name
   |  Line: 2
   |  Type: FieldNode
   |  Value: "asus"          ← القيمة من this.value
   +- (Leaf Node - No Children)
   ```

---

## 📊 ملخص: كيف يتم تخزين القيم؟

### 1. في FieldNode:
```java
public class FieldNode extends ASTNode {
    private String value;  // ← متغير خاص لتخزين القيمة
    
    public FieldNode(String fieldName, String value, int lineNumber) {
        super(fieldName, lineNumber);
        this.value = value;  // ← التخزين هنا!
    }
}
```

### 2. في ProductNode:
```java
public class ProductNode extends ASTNode {
    private List<FieldNode> fields = new ArrayList<>();  // ← قائمة الحقول
    
    public void addField(FieldNode field) {
        fields.add(field);  // ← إضافة الحقل (مع قيمته) للقائمة
    }
}
```

### 3. في ProgramNode:
```java
public class ProgramNode extends ASTNode {
    private List<ProductNode> products = new ArrayList<>();  // ← قائمة المنتجات
    
    public void addProduct(ProductNode product) {
        products.add(product);  // ← إضافة المنتج (مع جميع حقوله وقيمه)
    }
}
```

---

## 🔍 مثال عملي: استرجاع القيم

**إذا أردت الوصول للقيم من الكود:**

```java
// الحصول على AST
ASTNode ast = visitor.visit(tree);

// تحويل إلى ProgramNode
ProgramNode program = (ProgramNode) ast;

// الحصول على المنتج الأول
ProductNode product = program.getProducts().get(0);

// الحصول على الحقول
List<FieldNode> fields = product.getFields();

// استرجاع القيم
for (FieldNode field : fields) {
    String fieldName = field.getNodeName();  // "name", "price", إلخ
    String value = field.getValue();          // "asus", "800.0", إلخ
    System.out.println(fieldName + " = " + value);
}
```

**النتيجة:**
```
name = "asus"
price = 800.0
image = "C:\Users\Omar\Downloads\images.jfif"
details = "nice"
```

---

## 📝 الخلاصة

### ما تمثله AST؟
- **تمثيل منظم** للكود المصدري
- **بنية شجرية** تعكس العلاقات بين العناصر
- **عقد مخصصة** تحتفظ بالمعلومات المهمة

### كيف يتم تخزين القيم؟
1. **في FieldNode**: متغير `private String value`
2. **في ProductNode**: قائمة `List<FieldNode> fields` (كل FieldNode يحتوي على قيمته)
3. **في ProgramNode**: قائمة `List<ProductNode> products` (كل ProductNode يحتوي على حقوله)

### السيناريو الكامل:
```
الكود المصدري
    ↓
Tokenization (Lexer)
    ↓
Parse Tree (Parser)
    ↓
AST Construction (Visitor) ← هنا يتم تخزين القيم!
    ↓
AST في الذاكرة (Objects)
    ↓
الطباعة (printTree)
```

---

**الآن فهمت كيف تعمل AST وكيف يتم تخزين القيم! 🎉**

