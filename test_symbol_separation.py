# اختبار بسيط لفصل AST عن Symbol Table

output = """=== Testing Product Parser ===
Reading from file: test.txt

--- File Content ---
product {
  name = "asus"
  price = 800.0
  image = "test.jpg"
  details = "nice"
}

--- End of File Content ---

--- Parse Tree ---
(program (product product { ... }) <EOF>)

================================================================================
                    ABSTRACT SYNTAX TREE (AST)
                    Tree Structure with Node Details
================================================================================

+- Node: Program
|  Line: 1
|  Type: ProgramNode
|  Products Count: 1
...

==================================================================================
                    SYMBOL TABLE
==================================================================================
Current Scope Level: 1
Total Symbols: 4
================================================================
Scope Level 1:
----------------------------------------------------------------
  name            | VARIABLE   | String     | Line: 2    | Value: "asus"
  price           | VARIABLE   | Number     | Line: 3    | Value: 800.0
  image           | VARIABLE   | String     | Line: 4    | Value: "test.jpg"
  details         | VARIABLE   | String     | Line: 5    | Value: "nice"
================================================================

================================================================================
                   SYMBOL TABLE STATISTICS
================================================================================
Total Symbols: 4
Current Scope Level: 1
Total Scopes: 1
Is Empty: false

Symbols by Type:
  VARIABLE: 4
  FUNCTION: 0

Symbols by Scope:
  Scope 1: 4 symbols

Shadowed Symbols: 0
================================================================================
==================================================================================
"""

# اختبار الفصل
symbol_table_marker = "                    SYMBOL TABLE"

if symbol_table_marker in output:
    index = output.find(symbol_table_marker)
    if index > 0:
        ast_output = output[:index].strip()
        symbol_table_output = output[index:].strip()
        print("=== AST ===")
        print(ast_output[-200:])  # آخر 200 حرف
        print("\n=== Symbol Table ===")
        print(symbol_table_output[:500])  # أول 500 حرف
    else:
        print("لم يتم العثور على Symbol Table")
else:
    print("لم يتم العثور على العلامة")

