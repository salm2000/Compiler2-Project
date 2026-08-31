lexer grammar Jinja2Lexer;

@header {
package antlr;
}

// ================= DEFAULT MODE =================
JINJA_EXPR_START
    : '{{' -> pushMode(JINJA)
    ;

JINJA_STMT_START
    : '{%' -> pushMode(JINJA)
    ;

TEXT
    : ~[{%]+
    | '{' ~[{%]
    ;

WS
    : [ \t\r\n]+ -> skip
    ;

// Common tokens
COMMA : ',' ;
LPAREN : '(' ;
RPAREN : ')' ;
MINUS : '-' ;
HASH : '#' ;

// ================= JINJA MODE =================
mode JINJA;

JINJA_EXPR_END
    : '}}' -> popMode
    ;

JINJA_STMT_END
    : '%}' -> popMode
    ;

IF      : 'if' ;
ELIF    : 'elif' ;
ELSE    : 'else' ;
ENDIF   : 'endif' ;
FOR     : 'for' ;
ENDFOR  : 'endfor' ;
BLOCK   : 'block' ;
ENDBLOCK: 'endblock' ;
IN      : 'in' ;
NOT     : 'not' ;
AND     : 'and' ;
OR      : 'or' ;

PIPE : '|' ;
OP   : '==' | '!=' | '<' | '>' | '+' | '-' | '*' | '/' ;

ID
    : [a-zA-Z_][a-zA-Z0-9_]*
    ;

NUMBER
    : [0-9]+ ('.' [0-9]+)?
    ;

STRING
    : '"' (~["\r\n])* '"'
    | '\'' (~['\r\n])* '\''
    ;

BOOLEAN
    : 'true' | 'false' | 'none'
    | 'True' | 'False' | 'None'
    ;

WS_JINJA
    : [ \t\r\n]+ -> skip
    ;

