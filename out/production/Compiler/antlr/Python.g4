grammar Python;

@header {
package antlr;
}

/* =====================
   Parser Rules
   ===================== */
program
    : statement+ EOF
    ;

statement
    : assignment
    | expression
    | ifStatement
    | forStatement
    | functionDef
    | returnStatement
    | NEWLINE
    ;

assignment
    : ID '=' expression NEWLINE?
    ;

expression
    : expression op=('+' | '-' | '*' | '/' | '==' | '!=' | '<' | '>') expression
    | expression '[' expression ']'
    | expression '(' (expression (',' expression)*)? ')'
    | ID
    | NUMBER
    | STRING
    | BOOLEAN
    | '[' (expression (',' expression)*)? ']'
    | '(' expression ')'
    | 'not' expression
    | '-' expression
    ;

ifStatement
    : 'if' expression ':' suite ('elif' expression ':' suite)* ('else' ':' suite)?
    ;

forStatement
    : 'for' ID 'in' expression ':' suite
    ;

functionDef
    : 'def' ID '(' (ID (',' ID)*)? ')' ':' suite
    ;

returnStatement
    : 'return' expression? NEWLINE?
    ;

suite
    : NEWLINE INDENT statement+
    | statement
    ;

/* =====================
   Lexer Rules
   ===================== */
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
    : 'True'
    | 'False'
    | 'None'
    ;

INDENT
    : '    '
    | '\t'
    ;

NEWLINE
    : ('\r'? '\n')+
    ;

WS
    : [ \t]+ -> skip
    ;

COMMENT
    : '#' ~[\r\n]* -> skip
    ;

