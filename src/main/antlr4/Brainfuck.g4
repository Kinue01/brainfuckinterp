grammar Brainfuck;

@header {
    package io.github.kinue01.parser;
}

// Parser Rules
program
    : statement* EOF
    ;

statement
    : command
    | loop
    ;

loop
    : LBRACKET statement* RBRACKET
    ;

command
    : GT+
    | LT+
    | PLUS+
    | MINUS+
    | DOT
    | COMMA
    ;

// Lexer Rules
GT       : '>' ;
LT       : '<' ;
PLUS     : '+' ;
MINUS    : '-' ;
DOT      : '.' ;
COMMA    : ',' ;
LBRACKET : '[' ;
RBRACKET : ']' ;

// Ignore all other characters (whitespace and comments)
COMMENT  : ~[><+\-.,[\]]+ -> skip ;