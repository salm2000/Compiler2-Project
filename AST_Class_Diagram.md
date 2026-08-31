# Class Diagram - AST (Abstract Syntax Tree)

## 📊 المخطط الكامل

---

## 1. Class Diagram بصيغة PlantUML

```plantuml
@startuml AST_Class_Diagram

' الفئة الأساسية
abstract class ASTNode {
    # String nodeName
    # int lineNumber
    + String getNodeName()
    + int getLineNumber()
    + void printNodeInfo(String indent)
    + void printTree()
    + {abstract} void print(String indent)
    # void printChildren(...)
    # void printValue(...)
}

' ========== HTML Nodes ==========
class HTMLDocumentNode extends ASTNode {
    - List<ASTNode> nodes
    + void addNode(ASTNode node)
    + List<ASTNode> getNodes()
}

class HTMLElementNode extends ASTNode {
    - String tagName
    - List<HTMLAttributeNode> attributes
    - List<ASTNode> children
    - boolean isSelfClosing
    + void addAttribute(HTMLAttributeNode)
    + void addChild(ASTNode)
    + String getTagName()
}

class HTMLAttributeNode extends ASTNode {
    - String name
    - String value
    + String getName()
    + String getValue()
}

class HTMLTextNode extends ASTNode {
    - String text
    + String getText()
}

class HTMLCommentNode extends ASTNode {
    - String comment
    + String getComment()
}

class HTMLScriptNode extends ASTNode {
    - String script
}

class HTMLStyleNode extends ASTNode {
    - String style
}

' ========== CSS Nodes ==========
class CSSStylesheetNode extends ASTNode {
    - List<CSSRuleNode> rules
    + void addRule(CSSRuleNode)
    + List<CSSRuleNode> getRules()
}

class CSSRuleNode extends ASTNode {
    - List<CSSSelectorNode> selectors
    - List<CSSDeclarationNode> declarations
    + void addSelector(CSSSelectorNode)
    + void addDeclaration(CSSDeclarationNode)
}

class CSSSelectorNode extends ASTNode {
    - String selector
    + String getSelector()
}

class CSSDeclarationNode extends ASTNode {
    - String property
    - String value
    + String getProperty()
    + String getValue()
}

class CSSMediaQueryNode extends ASTNode {
    - String mediaQuery
    - List<CSSRuleNode> rules
}

' ========== Python Nodes ==========
class PythonProgramNode extends ASTNode {
    - List<ASTNode> statements
    + void addStatement(ASTNode)
    + List<ASTNode> getStatements()
}

class PythonFunctionNode extends ASTNode {
    - String functionName
    - List<String> parameters
    - List<ASTNode> body
    + void addParameter(String)
    + void addStatement(ASTNode)
}

class PythonIfNode extends ASTNode {
    - ASTNode condition
    - List<ASTNode> trueBranch
    - List<ASTNode> falseBranch
}

class PythonForNode extends ASTNode {
    - String variable
    - ASTNode iterable
    - List<ASTNode> body
}

class PythonAssignmentNode extends ASTNode {
    - String variableName
    - ASTNode value
}

class PythonExpressionNode extends ASTNode {
    - String expression
}

class PythonReturnNode extends ASTNode {
    - ASTNode value
}

' ========== Jinja2 Nodes ==========
class Jinja2TemplateNode extends ASTNode {
    - List<ASTNode> nodes
    + void addNode(ASTNode)
}

class Jinja2IfBlockNode extends ASTNode {
    - ASTNode condition
    - List<ASTNode> trueBranch
    - List<ASTNode> falseBranch
}

class Jinja2ForBlockNode extends ASTNode {
    - String variable
    - ASTNode iterable
    - List<ASTNode> body
}

class Jinja2VariableNode extends ASTNode {
    - String variableName
}

class Jinja2ExpressionNode extends ASTNode {
    - String expression
}

class Jinja2TextNode extends ASTNode {
    - String text
}

class Jinja2ElifBlockNode extends ASTNode {
    - ASTNode condition
    - List<ASTNode> body
}

' ========== Product Nodes ==========
class ProgramNode extends ASTNode {
    - List<ProductNode> products
    + void addProduct(ProductNode)
    + List<ProductNode> getProducts()
}

class ProductNode extends ASTNode {
    - List<FieldNode> fields
    + void addField(FieldNode)
    + List<FieldNode> getFields()
}

class FieldNode extends ASTNode {
    - String value
    + String getValue()
}

' ========== العلاقات ==========
ASTNode <|-- HTMLDocumentNode
ASTNode <|-- HTMLElementNode
ASTNode <|-- HTMLAttributeNode
ASTNode <|-- HTMLTextNode
ASTNode <|-- HTMLCommentNode
ASTNode <|-- HTMLScriptNode
ASTNode <|-- HTMLStyleNode

ASTNode <|-- CSSStylesheetNode
ASTNode <|-- CSSRuleNode
ASTNode <|-- CSSSelectorNode
ASTNode <|-- CSSDeclarationNode
ASTNode <|-- CSSMediaQueryNode

ASTNode <|-- PythonProgramNode
ASTNode <|-- PythonFunctionNode
ASTNode <|-- PythonIfNode
ASTNode <|-- PythonForNode
ASTNode <|-- PythonAssignmentNode
ASTNode <|-- PythonExpressionNode
ASTNode <|-- PythonReturnNode

ASTNode <|-- Jinja2TemplateNode
ASTNode <|-- Jinja2IfBlockNode
ASTNode <|-- Jinja2ForBlockNode
ASTNode <|-- Jinja2VariableNode
ASTNode <|-- Jinja2ExpressionNode
ASTNode <|-- Jinja2TextNode
ASTNode <|-- Jinja2ElifBlockNode

ASTNode <|-- ProgramNode
ASTNode <|-- ProductNode
ASTNode <|-- FieldNode

' Composition Relationships
HTMLDocumentNode *-- ASTNode : contains
HTMLElementNode *-- HTMLAttributeNode : has
HTMLElementNode *-- ASTNode : contains
CSSStylesheetNode *-- CSSRuleNode : contains
CSSRuleNode *-- CSSSelectorNode : has
CSSRuleNode *-- CSSDeclarationNode : has
PythonProgramNode *-- ASTNode : contains
ProductNode *-- FieldNode : has
ProgramNode *-- ProductNode : contains

@enduml
```

---

## 2. Class Diagram بصيغة نصية (ASCII)

```
┌─────────────────────────────────────────────────────────────┐
│                    ASTNode (Abstract)                        │
├─────────────────────────────────────────────────────────────┤
│ # String nodeName                                            │
│ # int lineNumber                                             │
├─────────────────────────────────────────────────────────────┤
│ + String getNodeName()                                       │
│ + int getLineNumber()                                        │
│ + void printNodeInfo(String indent)                          │
│ + void printTree()                                           │
│ + {abstract} void print(String indent)                      │
└─────────────────────────────────────────────────────────────┘
                              ▲
                              │
              ┌───────────────┼───────────────┬───────────────┐
              │               │               │               │
              │               │               │               │
┌─────────────┴────┐  ┌───────┴───────┐  ┌───┴──────┐  ┌─────┴──────┐
│   HTML Nodes     │  │   CSS Nodes   │  │  Python  │  │  Jinja2    │
│                  │  │               │  │  Nodes   │  │  Nodes     │
└──────────────────┘  └───────────────┘  └──────────┘  └────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    HTML Nodes                               │
├─────────────────────────────────────────────────────────────┤
│ HTMLDocumentNode                                            │
│   - List<ASTNode> nodes                                     │
│                                                             │
│ HTMLElementNode                                             │
│   - String tagName                                         │
│   - List<HTMLAttributeNode> attributes                     │
│   - List<ASTNode> children                                 │
│                                                             │
│ HTMLAttributeNode                                           │
│   - String name                                            │
│   - String value                                            │
│                                                             │
│ HTMLTextNode                                                │
│   - String text                                             │
│                                                             │
│ HTMLCommentNode, HTMLScriptNode, HTMLStyleNode             │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    CSS Nodes                                │
├─────────────────────────────────────────────────────────────┤
│ CSSStylesheetNode                                           │
│   - List<CSSRuleNode> rules                                 │
│                                                             │
│ CSSRuleNode                                                 │
│   - List<CSSSelectorNode> selectors                        │
│   - List<CSSDeclarationNode> declarations                 │
│                                                             │
│ CSSSelectorNode                                             │
│   - String selector                                        │
│                                                             │
│ CSSDeclarationNode                                          │
│   - String property                                        │
│   - String value                                            │
│                                                             │
│ CSSMediaQueryNode                                           │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Python Nodes                             │
├─────────────────────────────────────────────────────────────┤
│ PythonProgramNode                                           │
│   - List<ASTNode> statements                               │
│                                                             │
│ PythonFunctionNode                                          │
│   - String functionName                                    │
│   - List<String> parameters                                │
│   - List<ASTNode> body                                     │
│                                                             │
│ PythonIfNode                                                │
│   - ASTNode condition                                      │
│   - List<ASTNode> trueBranch                               │
│   - List<ASTNode> falseBranch                              │
│                                                             │
│ PythonForNode, PythonAssignmentNode,                       │
│ PythonExpressionNode, PythonReturnNode                     │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Jinja2 Nodes                             │
├─────────────────────────────────────────────────────────────┤
│ Jinja2TemplateNode                                          │
│   - List<ASTNode> nodes                                    │
│                                                             │
│ Jinja2IfBlockNode                                           │
│   - ASTNode condition                                      │
│   - List<ASTNode> trueBranch                               │
│                                                             │
│ Jinja2ForBlockNode                                          │
│   - String variable                                        │
│   - ASTNode iterable                                       │
│                                                             │
│ Jinja2VariableNode, Jinja2ExpressionNode,                  │
│ Jinja2TextNode, Jinja2ElifBlockNode                        │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Product Nodes                             │
├─────────────────────────────────────────────────────────────┤
│ ProgramNode                                                 │
│   - List<ProductNode> products                             │
│                                                             │
│ ProductNode                                                 │
│   - List<FieldNode> fields                                 │
│                                                             │
│ FieldNode                                                   │
│   - String value                                            │
└─────────────────────────────────────────────────────────────┘
```

---

## 3. العلاقات (Relationships)

### 3.1 Inheritance (الوراثة)
```
ASTNode (Parent)
    │
    ├── HTMLDocumentNode
    ├── HTMLElementNode
    ├── HTMLAttributeNode
    ├── CSSStylesheetNode
    ├── CSSRuleNode
    ├── PythonProgramNode
    ├── PythonFunctionNode
    ├── Jinja2TemplateNode
    ├── ProgramNode
    ├── ProductNode
    └── FieldNode
    ... (جميع العقد ترث من ASTNode)
```

### 3.2 Composition (التجميع)

#### HTML:
```
HTMLDocumentNode
    └── contains → List<ASTNode> (HTMLElementNode, HTMLTextNode, etc.)

HTMLElementNode
    ├── contains → List<HTMLAttributeNode>
    └── contains → List<ASTNode> (children)
```

#### CSS:
```
CSSStylesheetNode
    └── contains → List<CSSRuleNode>

CSSRuleNode
    ├── contains → List<CSSSelectorNode>
    └── contains → List<CSSDeclarationNode>
```

#### Python:
```
PythonProgramNode
    └── contains → List<ASTNode> (statements)

PythonFunctionNode
    └── contains → List<ASTNode> (body)

PythonIfNode
    ├── contains → List<ASTNode> (trueBranch)
    └── contains → List<ASTNode> (falseBranch)
```

#### Product:
```
ProgramNode
    └── contains → List<ProductNode>

ProductNode
    └── contains → List<FieldNode>
```

---

## 4. المخطط المبسط (Simplified Diagram)

```
                    ┌──────────────┐
                    │   ASTNode    │
                    │  (Abstract)  │
                    └──────┬───────┘
                           │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
   ┌────┴────┐        ┌─────┴─────┐      ┌─────┴─────┐
   │  HTML   │        │    CSS    │      │  Python   │
   │  Nodes  │        │   Nodes   │      │   Nodes   │
   └─────────┘        └───────────┘      └───────────┘
        │                   │                   │
   ┌────┴────┐        ┌─────┴─────┐      ┌─────┴─────┐
   │Document│        │Stylesheet │      │  Program  │
   │Element │        │   Rule    │      │ Function  │
   │Attribute│       │ Selector  │      │    If     │
   │  Text   │       │Declaration│      │   For     │
   └─────────┘       └───────────┘      └───────────┘
```

---

## 5. المخطط التفصيلي للعلاقات

### 5.1 HTML Hierarchy:
```
HTMLDocumentNode
    │
    └── HTMLElementNode
            │
            ├── HTMLAttributeNode (0..*)
            └── ASTNode (children) (0..*)
                    │
                    ├── HTMLElementNode
                    ├── HTMLTextNode
                    └── HTMLCommentNode
```

### 5.2 CSS Hierarchy:
```
CSSStylesheetNode
    │
    └── CSSRuleNode (0..*)
            │
            ├── CSSSelectorNode (1..*)
            └── CSSDeclarationNode (1..*)
```

### 5.3 Python Hierarchy:
```
PythonProgramNode
    │
    └── ASTNode (statements) (0..*)
            │
            ├── PythonFunctionNode
            │       └── ASTNode (body) (0..*)
            ├── PythonIfNode
            │       ├── ASTNode (trueBranch) (0..*)
            │       └── ASTNode (falseBranch) (0..*)
            ├── PythonForNode
            │       └── ASTNode (body) (0..*)
            └── PythonAssignmentNode
```

### 5.4 Product Hierarchy:
```
ProgramNode
    │
    └── ProductNode (0..*)
            │
            └── FieldNode (1..*)
```

---

## 6. الميزات المشتركة

### جميع العقد تحتوي على:
- `nodeName`: اسم العقدة
- `lineNumber`: رقم السطر في الكود الأصلي
- `print(String indent)`: طريقة للطباعة

### العقد المركبة (Composite Nodes):
- تحتوي على قوائم من العقد الأخرى
- تستخدم `List<ASTNode>` أو `List<SpecificNode>`

### العقد الورقية (Leaf Nodes):
- لا تحتوي على أبناء
- تحتفظ بقيم فقط (مثل `FieldNode.value`)

---

## 7. كيفية استخدام المخطط

### للتحويل إلى صورة:
1. استخدم PlantUML: http://www.plantuml.com/plantuml/
2. انسخ كود PlantUML من القسم 1
3. الصقه في الموقع
4. احفظ الصورة

### للعرض في Word:
1. انسخ المخطط النصي من القسم 2
2. استخدم خط monospace (Courier New)
3. أو استخدم PlantUML لإنشاء صورة

---

## 8. الملخص

- **فئة أساسية واحدة**: `ASTNode` (abstract)
- **4 مجموعات رئيسية**: HTML, CSS, Python, Jinja2
- **علاقة وراثة**: جميع العقد ترث من `ASTNode`
- **علاقة تجميع**: العقد المركبة تحتوي على قوائم من العقد الأخرى
- **إجمالي العقد**: ~35 عقدة مختلفة

---

**نهاية Class Diagram**

