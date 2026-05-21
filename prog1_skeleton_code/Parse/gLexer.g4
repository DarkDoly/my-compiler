
lexer grammar gLexer;

@header {
   package Parse.antlr_build;
}


@members {
   StringBuilder sb;

   // I was asked to implement this but I did not use it, the reason this was not used
   // is because when I run run_solution.sh, it defines octals and hexidecimal numbers as just...
   // "DECIMAL_LITERALS", so while I could go ahead and use this to translate those numbers, 
   // I've decided against it to match what the solution is asking of me.
   private int stringToInt(String target) {
      
      // Hexadecimal stringToInt
      if (target.startsWith("0x") || target.startsWith("0X")) {
         return Integer.parseInt(target.substring(2), 16);
      }

      // Octal stringToInt
      if (target.startsWith("0") && target.length() > 1) {
         // Octal (leading zero)
         return Integer.parseInt(target.substring(1), 8);
      }

      // Regular Decimal stringToInt
      return Integer.parseInt(target, 10);
   }


}

// Starter Fragments and ADD (Don't Touch)
fragment ALPHA 
         : [A-Za-z]
         ;

fragment DIGIT
         : [0-9]
         ;

ADD 
         : '+'
         ;

// My Fragments

// Fragment for Hex Digits
fragment HEX_DIGIT 
         : [0-9a-fA-F]
         ;

// Fragment for Octal Digits
fragment OCT_DIGIT 
         : [0-7] 
         ;

fragment UNDERSCORE
         : '_'
         ;

// Keywords
VAR      : 'var';
FUN      : 'fun';
WHILE    : 'while';
CONST    : 'const';
STRING   : 'string';
VOID     : 'void';
RETURN   : 'return';
IF       : 'if';
ELSE     : 'else';
BREAK    : 'break';
INT      : 'int';
TYPEDEF  : 'typedef';
STRUCT   : 'struct';
UNION    : 'union';

// Operators
LT       : '<';
AND      : '&&';
OR       : '||';
STAR      : '*';
TILDE    : '~';
EQ       : '==';
ASSIGN   : '=';
DOT      : '.';
ARROW    : '->';

// Punctuators
LCURLY   : '{';
RCURLY   : '}';
COMMA    : ',';
LPAREN   : '(';
RPAREN   : ')';
BITWISEAND      : '&';
BITWISEOR     : '|';
NOT     : '!';
SEMICOLON     : ';';
COLON    : ':';
LSQUARE   : '[';
RSQUARE   : ']';

// Identifiers
// Different underscores are required because test files contain some ALPHA + UNDERSCORE
// and others contain ALPHA + DIGIT + UNDERSCORE
ID       : (ALPHA | UNDERSCORE)
           (ALPHA | DIGIT | '_')*
         ;

// Integer constants
DECIMAL_LITERAL
         :   '0' [xX] HEX_DIGIT+
         |   '0' OCT_DIGIT+
         |   [1-9] DIGIT*
         |   '0'
         ;

// Strings
// Goes near the bottom to not "steal" input placed earlier
// text between quotes, "\\ matches any character except " and \, * zero or more characters
// the String text is used to strip the quotes from what's inside the token
STRING_LITERAL
    : '"'
      { 
         sb = new StringBuilder(); 
      }
      (
          '\\' 'n'  { sb.append('\n'); }
        | '\\' 't'  { sb.append('\t'); }
        | '\\' 'r'  { sb.append('\r'); }
        | '\\' 'b' { sb.append('\b'); }
        | '\\' 'f' { sb.append('\f'); }
        | '\\' 'a' { sb.append('\u0007'); }
        | '\\' 'v' { sb.append('\u000B'); }
        | '\\' '"' { sb.append('\\'); sb.append('"'); }
        | '\\' '"'  { sb.append('"'); }
        | '\\' '\\' { sb.append('\\'); }
        | '\\' '?'  { sb.append('?'); } 
        | '\\' '\'' { sb.append('\''); }


         // Octal in strings, necessary for certain escape character behavior.
         
         // LA ANTLR specific logic code to manage lookahead, put in here could not be put inside of a fragment. 
         // fixed ambiguity with how octal characters were being processed in string builder specifically.
        | '\\' OCT_DIGIT OCT_DIGIT? OCT_DIGIT?
         
         {
            int value = 0;
            int count = 0;

            // Walk backwards over the matched digits
            for (int i = 1; i <= 3; i++) {
               int c = _input.LA(-i);
               if (c < '0' || c > '7') break;
               value += (c - '0') << (3 * count);
               count++;
            }

            sb.append((char) value);
        }
         
         //Hex in strings, same behavior as described above but for hexidecimal
        | '\\' 'x' HEX_DIGIT HEX_DIGIT?
         {
            int hexValue = Character.digit(_input.LA(-1), 16);
            if (_input.LA(-2) != 'x') {
               hexValue += Character.digit(_input.LA(-2), 16) * 16;
            }
            sb.append((char) hexValue);
         }

        | ~["\\\r\n] { sb.append((char)_input.LA(-1)); }
      )*
      '"'
      { 
         setText(sb.toString()); 

         // fixes the, line =, col =, issues
         _tokenStartCharPositionInLine = getCharPositionInLine() - 1;
         _tokenStartCharIndex = getCharIndex() - 1;
      }
    ;



// Line Comments
// Tells the lexer to skip everything except a new line after //
LINE_COMMENT
    : '//' ~[\r\n]* -> skip
    ;

// Block Comments
// Tells the lexer to skip everything in the /**/ block,
// but to not consume everything if there are multiple /**/ in the code, hence the .*?
BLOCK_COMMENT
    : '/*' .*? '*/' -> skip
    ;

// Whitespace (skip)
// Goes at the very bottom
WS       : [ \t\r\n]+ -> skip;