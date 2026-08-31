# مخططات AST للعرض في التقرير

## مخطط 1: AST لملف HTML بسيط

### الكود المصدري:
```html
<html>
  <head>
    <title>My Test Page</title>
  </head>
  <body>
    <h1>Hello World</h1>
    <p class="intro">This is a test.</p>
  </body>
</html>
```

### المخطط الهرمي:

```
                    HTMLDocumentNode (Line: 1)
                              |
                              |
                    HTMLElementNode: html
                              |
                +-------------+-------------+
                |                           |
    HTMLElementNode: head      HTMLElementNode: body
                |                           |
    HTMLElementNode: title         +--------+--------+
                |                  |                 |
    HTMLTextNode: "My Test Page"   |                 |
                        HTMLElementNode: h1  HTMLElementNode: p
                                  |                 |
                        HTMLTextNode: "Hello World"  |
                                                    |
                                    +---------------+---+
                                    |                   |
                    HTMLAttributeNode: class="intro"  HTMLTextNode: "This is a test."
```

### الوصف:
- **الجذر**: `HTMLDocumentNode` يمثل المستند الكامل
- **المستوى الأول**: عنصر `<html>` يحتوي على `<head>` و `<body>`
- **المستوى الثاني**: `<head>` يحتوي على `<title>`، و `<body>` يحتوي على `<h1>` و `<p>`
- **المستوى الثالث**: النصوص والخصائص

---

## مخطط 2: AST لبرنامج Python

### الكود المصدري:
```python
x = 10
y = 20
if x > y:
    print("x is greater")
else:
    print("y is greater")
```

### المخطط الهرمي:

```
                    PythonProgramNode (Line: 1)
                              |
        +---------------------+---------------------+
        |                     |                     |
PythonAssignmentNode    PythonAssignmentNode   PythonIfNode
   x = 10 (Line: 1)         y = 20 (Line: 2)    (Line: 3)
        |                     |                     |
PythonExpressionNode    PythonExpressionNode    +---+
     10 (Line: 1)           20 (Line: 2)         |   |
                                    PythonExpressionNode: x > y
                                    |
                    +---------------+---------------+
                    |                               |
        PythonBlockNode (True)          PythonBlockNode (False)
        (Line: 4)                        (Line: 6)
                    |                               |
        PythonFunctionCallNode          PythonFunctionCallNode
        print("x is greater")           print("y is greater")
```

### الوصف:
- **الجذر**: `PythonProgramNode` يمثل البرنامج الكامل
- **التعيينات**: عقد `PythonAssignmentNode` للمتغيرات
- **الشروط**: عقدة `PythonIfNode` تحتوي على شرط وفرعين (true/false)
- **الدوال**: عقد `PythonFunctionCallNode` لاستدعاءات الدوال

---

## مخطط 3: AST لملف CSS

### الكود المصدري:
```css
body {
    margin: 0;
    padding: 20px;
}

.header {
    font-size: 24px;
    color: red;
}
```

### المخطط الهرمي:

```
                    CSSStylesheetNode (Line: 1)
                              |
        +---------------------+---------------------+
        |                                             |
    CSSRuleNode (Line: 1)                    CSSRuleNode (Line: 6)
        |                                             |
    +---+---+                                    +---+---+
    |       |                                    |       |
CSSSelectorNode    CSSDeclarations        CSSSelectorNode    CSSDeclarations
  body (Line: 1)    (Line: 2-3)            .header (Line: 6)   (Line: 7-8)
        |                   |                       |                   |
    +---+---+           +---+---+               +---+---+           +---+---+
    |       |           |       |               |       |           |       |
CSSDeclarationNode  CSSDeclarationNode    CSSDeclarationNode  CSSDeclarationNode
margin = 0          padding = 20px        font-size = 24px    color = red
(Line: 2)            (Line: 3)            (Line: 7)            (Line: 8)
```

### الوصف:
- **الجذر**: `CSSStylesheetNode` يمثل ملف CSS كامل
- **القواعد**: كل `CSSRuleNode` تمثل قاعدة CSS واحدة
- **المحددات**: `CSSSelectorNode` يمثل المحدد (body, .header)
- **الإعلانات**: `CSSDeclarationNode` يمثل كل خاصية وقيمتها

---

## مخطط 4: AST لقالب Jinja2

### الكود المصدري:
```jinja2
Hello {{ name }}!
{% if age > 18 %}
    You are an adult.
{% else %}
    You are a minor.
{% endif %}
{% for item in items %}
    {{ item }}
{% endfor %}
```

### المخطط الهرمي:

```
                    Jinja2TemplateNode (Line: 1)
                              |
        +---------------------+---------------------+---------------------+
        |                     |                     |                     |
Jinja2TextNode        Jinja2VariableNode    Jinja2IfBlockNode    Jinja2ForBlockNode
"Hello " (Line: 1)    {{ name }} (Line: 1)   (Line: 2)            (Line: 6)
                              |
                    Jinja2ExpressionNode: name
                              |
                    +---------+---------+
                    |                   |
        Jinja2TextNode (True)   Jinja2TextNode (False)
        "You are an adult."     "You are a minor."
        (Line: 3)               (Line: 5)
```

### الوصف:
- **الجذر**: `Jinja2TemplateNode` يمثل القالب الكامل
- **النصوص**: `Jinja2TextNode` للنصوص العادية
- **المتغيرات**: `Jinja2VariableNode` للمتغيرات {{ }}
- **الكائنات**: `Jinja2IfBlockNode` و `Jinja2ForBlockNode` للكائنات {% %}

---

## مخطط 5: بنية AST العامة (General Structure)

### التصنيف الهرمي العام:

```
                        ASTNode (Abstract Base Class)
                                    |
        +---------------------------+---------------------------+
        |                           |                           |
    HTML Nodes                  CSS Nodes                  Python Nodes
        |                           |                           |
    +---+---+                   +---+---+                   +---+---+
    |       |                   |       |                   |       |
Document  Element          Stylesheet  Rule            Program  Function
  Node     Node              Node      Node              Node     Node
    |       |                   |       |                   |       |
  Root    Children          Rules   Selector          Statements  Body
          (Elements)         Array   + Declarations      Array      Block
```

### العلاقات:
- **وراثة**: جميع العقد ترث من `ASTNode`
- **تجميع**: العقد تحتوي على قوائم من الأبناء
- **تسلسل**: كل عقدة تحتفظ برقم السطر

---

## مخطط 6: Symbol Table Structure

### مثال على Scopes المتداخلة:

```
Global Scope (Level 1)
├── Symbol: x (int, value=10)
├── Symbol: y (int, value=20)
└── Symbol: calculate (function)
    |
    Function Scope (Level 2)
    ├── Symbol: temp (int, value=100)
    └── Symbol: result (int)
        |
        Nested Scope (Level 3)
        └── Symbol: local (String, value="local")
```

### المخطط البصري:

```
Scope Stack: [1, 2, 3]
                |
        +-------+-------+
        |               |
    Level 1          Level 2
    (Global)         (Function)
        |               |
    +---+---+       +---+---+
    |   |   |       |       |
    x   y   calc    temp   result
                |       |
            Level 3 (Nested)
                |
                local
```

---

## ملاحظات للعرض في Word

### 1. نسخ المخططات:
- يمكن نسخ أي مخطط ولصقه في Word
- المخططات بصيغة ASCII Art

### 2. تحسين العرض:
- استخدم خط monospace (Courier New, Consolas)
- حجم الخط: 10-12
- محاذاة: يسار

### 3. إضافة ألوان (اختياري):
- الجذر: أزرق
- العقد الوسطى: أخضر
- العقد الورقية: رمادي

### 4. تحويل إلى صور:
- يمكن استخدام أدوات مثل ASCII Art Generator
- أو رسم المخططات يدوياً في Word

---

**نهاية المخططات**

