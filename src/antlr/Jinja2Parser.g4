parser grammar Jinja2Parser;

@header {
package antlr;
}

options {
    tokenVocab = Jinja2Lexer;
}

template
    : (text | jinjaBlock)* EOF
    ;

jinjaBlock
    : variable
    | ifBlock
    | forBlock
    | block
    | comment
    ;

variable
    : JINJA_EXPR_START expression JINJA_EXPR_END
    ;

ifBlock
    : JINJA_STMT_START IF expression JINJA_STMT_END
      template
      (JINJA_STMT_START ELIF expression JINJA_STMT_END template)*
      (JINJA_STMT_START ELSE JINJA_STMT_END template)?
      JINJA_STMT_START ENDIF JINJA_STMT_END
    ;

forBlock
    : JINJA_STMT_START FOR ID (COMMA ID)? IN expression JINJA_STMT_END
      template
      JINJA_STMT_START ENDFOR JINJA_STMT_END
    ;

block
    : JINJA_STMT_START BLOCK ID JINJA_STMT_END
      template
      JINJA_STMT_START ENDBLOCK JINJA_STMT_END
    ;

comment
    : JINJA_STMT_START HASH .*? HASH JINJA_STMT_END
    ;

expression
    : expression OP expression
    | expression PIPE filter
    | ID
    | NUMBER
    | STRING
    | BOOLEAN
    | LPAREN expression RPAREN
    | MINUS expression
    | NOT expression
    ;

filter
    : ID (LPAREN (expression (COMMA expression)*)? RPAREN)?
    ;

text
    : TEXT
    ;

