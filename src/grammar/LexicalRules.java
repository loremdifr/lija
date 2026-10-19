package grammar;

import tokenization.TokenType;

import java.util.ArrayList;
import java.util.Set;

//rules to create tokens from strings, used in the Lexer

//TODO: this NEEDS to be an enum for the lexer to use it and get full completion
public class LexicalRules{

	record Rule(
		String[] from,
		String[] contains,
		String[] one_of,
		String[] until,
		String[] unless,
		TokenType produces
	){
		public Rule(String from, String until, String unless, TokenType produces){
			this(new String[]{from}, null, null, new String[]{until}, new String[]{unless}, produces);
		}

		public Rule(String from, String[] until, TokenType produces){
			this(new String[]{from}, null, null, until, null, produces);
		}

		public Rule(String from, String until, TokenType produces){
			this(new String[]{from}, null, null, new String[]{until}, null, produces);
		}

		public Rule(String symbol, TokenType produces){
			this(new String[]{symbol}, null, null, null, null, produces);
		}

		public Rule(Operator o, TokenType produces){
			this(o.symbol(), produces);
		}
	}

	static private final Set<Rule> rules;

	static{
		//these need to move somewhere else to be able to use this thing as an enum
		final var DIGITS      = Expr.digits.toArray(String[]::new);
		final var LETTERS     = Expr.letters.toArray(String[]::new);
		final var ALPHANUM    = Expr.alphanum.toArray(String[]::new);
		final var WHITESPACES = Expr.whitespaces.toArray(String[]::new);

		var r = new ArrayList<Rule>();

		//whitespace
		r.add(new Rule(
			WHITESPACES,
			WHITESPACES,
			null,
			null,
			null,
			TokenType.WHITESPACE
		));

		//token separators
		r.add(new Rule(",", TokenType.SEPARATOR));
		r.add(new Rule(";",  TokenType.SEPARATOR));

		//TODO: dot token?

		//comments
		r.add(new Rule("//", "\n", TokenType.COMMENT_LINE));
		r.add(new Rule("/*", "*/", TokenType.COMMENT_BLOCK));
		r.add(new Rule("/#", WHITESPACES, TokenType.COMMENT_FORM));

		//enclosers
		r.add(new Rule("(", TokenType.PARENS_OPEN));
		r.add(new Rule(")", TokenType.PARENS_CLOSE));
		r.add(new Rule("[", TokenType.BRACKET_OPEN));
		r.add(new Rule("]", TokenType.BRACKET_CLOSE));
		r.add(new Rule("{", TokenType.BRACE_OPEN));
		r.add(new Rule("}", TokenType.BRACE_CLOSE));

		//operators
		r.add(new Rule(Operator.ADD,                 TokenType.OPERATOR_ADD));
		r.add(new Rule(Operator.SUBTRACT,            TokenType.OPERATOR_SUB));
		r.add(new Rule(Operator.MULTIPLY,            TokenType.OPERATOR_MUL));
		r.add(new Rule(Operator.DIVIDE,              TokenType.OPERATOR_DIV));
		r.add(new Rule(Operator.MODULO,              TokenType.OPERATOR_MOD));
		r.add(new Rule(Operator.AND,                 TokenType.OPERATOR_AND));
		r.add(new Rule(Operator.OR,                  TokenType.OPERATOR_OR));
		r.add(new Rule(Operator.NOT,                 TokenType.OPERATOR_NOT));
		r.add(new Rule(Operator.IS_GREATER,          TokenType.OPERATOR_GT));
		r.add(new Rule(Operator.IS_GREATER_OR_EQUAL, TokenType.OPERATOR_GTE));
		r.add(new Rule(Operator.IS_LESS,             TokenType.OPERATOR_LT));
		r.add(new Rule(Operator.IS_LESS_OR_EQUAL,    TokenType.OPERATOR_LTE));
		r.add(new Rule(Operator.IS_EQUAL,            TokenType.OPERATOR_EQ));
		r.add(new Rule(Operator.IS_NOT_EQUAL,        TokenType.OPERATOR_NEQ));

		//literals for primitive types
		r.add(new Rule("null",  TokenType.NULL));
		r.add(new Rule("true",  TokenType.TRUE));
		r.add(new Rule("false", TokenType.FALSE));
		r.add(new Rule("\"", "\"", "\\\"", TokenType.STRING));
		r.add(new Rule("'",  "'",  "\\'", TokenType.CHAR));

		//int
		r.add(new Rule(
			new String[]{"+","-","0","1","2","3","4","5","6","7","8","9","0"},
			DIGITS, null, null, null, TokenType.INT));

		//float
		r.add(new Rule(
			new String[]{".","+","-","0","1","2","3","4","5","6","7","8","9","0"},
			new String[]{".","0","1","2","3","4","5","6","7","8","9","0"},
			new String[]{"."},
			new String[]{"f"},
			null,
			TokenType.FLOAT));

		//symbol
		r.add(new Rule(
			LETTERS, ALPHANUM,
			null, null, null,
			TokenType.SYMBOL));

		rules = Set.copyOf(r);
	}

}
