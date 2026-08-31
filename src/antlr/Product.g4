grammar Product;

/* =====================
   Parser Rules
   ===================== */
program
    : product+ EOF
    ;

product
    : 'product' '{' productField+ '}'
    ;

productField
    : 'name'   '=' STRING
    | 'price'  '=' NUMBER
    | 'image'  '=' STRING
    | 'details' '=' STRING
    ;

/* =====================
   Lexer Rules
   ===================== */
STRING
    : '"' (~["\r\n])* '"'
    ;

NUMBER
    : [0-9]+ ('.' [0-9]+)?
    ;

WS
    : [ \t\r\n]+ -> skip
    ;