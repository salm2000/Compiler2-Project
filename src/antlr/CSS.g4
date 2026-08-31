grammar CSS;

@header {
package antlr;
}

/* =====================
   Parser Rules
   ===================== */

stylesheet
    : (rule | mediaQuery)* EOF
    ;

rule
    : selectorList LBRACE declaration* RBRACE
    ;

mediaQuery
    : MEDIA mediaCondition LBRACE rule* RBRACE
    ;

mediaCondition
    : LPAREN ID COLON value RPAREN
    | ID
    ;

selectorList
    : selector (COMMA selector)*
    ;

selector
    : simpleSelector (combinator simpleSelector)*
    ;

simpleSelector
    : elementName?
      (classSelector
      | idSelector
      | attributeSelector
      | pseudoSelector)*
    ;

elementName
    : ID
    | STAR
    ;

classSelector
    : DOT ID
    ;

idSelector
    : HASH ID
    ;

attributeSelector
    : LBRACK ID (EQUAL STRING)? RBRACK
    ;

pseudoSelector
    : COLON ID
    | COLON COLON ID
    ;

combinator
    : GREATER
    | PLUS
    | TILDE
    ;

declaration
    : property COLON value SEMI
    ;

property
    : ID
    ;

value
    : valueItem+
    ;

valueItem
    : NUMBER UNIT?
    | COLOR
    | STRING
    | functionCall
    | ID
    | COMMA
    ;

functionCall
    : ID LPAREN value (COMMA value)* RPAREN
    ;

/* =====================
   Lexer Rules
   ===================== */

/* Keywords */
MEDIA      : '@media' ;

/* Symbols */
LBRACE     : '{' ;
RBRACE     : '}' ;
LPAREN     : '(' ;
RPAREN     : ')' ;
LBRACK     : '[' ;
RBRACK     : ']' ;
COLON      : ':' ;
SEMI       : ';' ;
COMMA      : ',' ;
DOT        : '.' ;
HASH       : '#' ;
STAR       : '*' ;
EQUAL      : '=' ;
GREATER    : '>' ;
PLUS       : '+' ;
TILDE      : '~' ;

/* Identifiers */
ID
    : [a-zA-Z_-][a-zA-Z0-9_-]*
    ;

/* Literals */
NUMBER
    : [0-9]+ ('.' [0-9]+)?
    ;

UNIT
    : 'px' | 'em' | 'rem' | '%' | 'vh' | 'vw' | 'pt' | 'cm' | 'mm' | 'in'
    ;

STRING
    : '"' ~["\r\n]* '"'
    | '\'' ~['\r\n]* '\''
    ;

COLOR
    : '#' [0-9a-fA-F] ([0-9a-fA-F] ([0-9a-fA-F] ([0-9a-fA-F] ([0-9a-fA-F] ([0-9a-fA-F])?)?)?)?)?
    | 'rgb(' NUMBER ',' NUMBER ',' NUMBER ')'
    | 'rgba(' NUMBER ',' NUMBER ',' NUMBER ',' NUMBER ')'
    ;

/* Whitespace & comments */
WS
    : [ \t\r\n]+ -> skip
    ;

COMMENT
    : '/*' .*? '*/' -> skip
    ;
