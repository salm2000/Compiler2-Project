grammar HTML;

@header {
package antlr;
}

/* =====================
   Parser Rules
   ===================== */

document
    : node* EOF
    ;

node
    : element
    | TEXT
    | COMMENT
    ;

element
    : normalElement
    | selfClosingElement
    | scriptElement
    | styleElement
    ;

normalElement
    : OPEN_TAG elementName attribute* CLOSE
      node*
      CLOSE_TAG elementName CLOSE
    ;

selfClosingElement
    : OPEN_TAG elementName attribute* SLASH_CLOSE
    ;

scriptElement
    : SCRIPT_OPEN SCRIPT_BODY SCRIPT_CLOSE
    ;

styleElement
    : STYLE_OPEN STYLE_BODY STYLE_CLOSE
    ;

elementName
    : ID
    ;

attribute
    : ID '=' STRING
    | ID
    ;

/* =====================
   Lexer Rules
   ===================== */

/*
 * IMPORTANT: Order matters! More specific rules must come first.
 * Rules that match longer strings should come before shorter ones.
 */

COMMENT
    : '<!--' .*? '-->'
    ;

SCRIPT_OPEN
    : '<script' (~[>])* '>'
    ;

SCRIPT_CLOSE
    : '</script>'
    ;

STYLE_OPEN
    : '<style' (~[>])* '>'
    ;

STYLE_CLOSE
    : '</style>'
    ;

CLOSE_TAG
    : '</'
    ;

SLASH_CLOSE
    : '/>'
    ;

OPEN_TAG
    : '<'
    ;

CLOSE
    : '>'
    ;

SCRIPT_BODY
    : (~[<] | '<' ~[/] | '</' ~[sS] | '</s' ~[cC] | '</sc' ~[rR] | '</scr' ~[iI] | '</scri' ~[pP] | '</script' ~[>])+
    ;

STYLE_BODY
    : (~[<] | '<' ~[/] | '</' ~[sS] | '</s' ~[tT] | '</st' ~[yY] | '</sty' ~[lL] | '</styl' ~[eE] | '</style' ~[>])+
    ;

ID
    : [a-zA-Z][a-zA-Z0-9_-]*
    ;

STRING
    : '"' (~["\r\n])* '"'
    | '\'' (~['\r\n])* '\''
    ;

TEXT
    : ~[<]+
    ;

WS
    : [ \t\r\n]+ -> skip
    ;
