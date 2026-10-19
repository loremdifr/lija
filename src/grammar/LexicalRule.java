package grammar;

import exceptions.MissingCloseDoubleQuoteException;
import exceptions.MissingCloseSingleQuoteException;
import tokenization.TokenType;

import java.util.HashMap;

import static grammar.Expr.*;

//rules to create tokens from strings, used in the Lexer

public enum LexicalRule{

	//whitespce
	WHITESPACE(
		WHITESPACES,
		WHITESPACES,
		null,
		null,
		null,
		TokenType.WHITESPACE
	),

	//token separators
	SEPARATOR_COMMA(",",     TokenType.SEPARATOR),
	SEPARATOR_SEMICOLON(";", TokenType.SEPARATOR),

	//TODO: dot token?

	//comments
	COMMENT_LINE("//",  "\n",        TokenType.COMMENT_LINE),
	COMMENT_BLOCK("/*", "*/",        TokenType.COMMENT_BLOCK, true),
	COMMENT_FORM("/#",  WHITESPACES, TokenType.COMMENT_FORM),

	//enclosers
	PARENS_OPEN("(",   TokenType.PARENS_OPEN),
	PARENS_CLOSE(")",  TokenType.PARENS_CLOSE),
	BRACKET_OPEN("[",  TokenType.BRACKET_OPEN),
	BRACKET_CLOSE("]", TokenType.BRACKET_CLOSE),
	BRACE_OPEN("{",    TokenType.BRACE_OPEN),
	BRACE_CLOSE("}",   TokenType.BRACE_CLOSE),

	//operators
	OPERATOR_ADD(Operator.ADD,                 TokenType.OPERATOR_ADD),
	OPERATOR_SUB(Operator.SUBTRACT,            TokenType.OPERATOR_SUB),
	OPERATOR_MUL(Operator.MULTIPLY,            TokenType.OPERATOR_MUL),
	OPERATOR_DIV(Operator.DIVIDE,              TokenType.OPERATOR_DIV),
	OPERATOR_MOD(Operator.MODULO,              TokenType.OPERATOR_MOD),
	OPERATOR_AND(Operator.AND,                 TokenType.OPERATOR_AND),
	OPERATOR_OR(Operator.OR,                   TokenType.OPERATOR_OR),
	OPERATOR_NOT(Operator.NOT,                 TokenType.OPERATOR_NOT),
	OPERATOR_GT(Operator.IS_GREATER,           TokenType.OPERATOR_GT),
	OPERATOR_GTE(Operator.IS_GREATER_OR_EQUAL, TokenType.OPERATOR_GTE),
	OPERATOR_LT(Operator.IS_LESS,              TokenType.OPERATOR_LT),
	OPERATOR_LTE(Operator.IS_LESS_OR_EQUAL,    TokenType.OPERATOR_LTE),
	OPERATOR_EQ(Operator.IS_EQUAL,             TokenType.OPERATOR_EQ),
	OPERATOR_NEQ(Operator.IS_NOT_EQUAL,        TokenType.OPERATOR_NEQ),

	//literals for primitive types
	NULL   ("null",               TokenType.NULL),
	TRUE   ("true",               TokenType.TRUE),
	FALSE  ("false",              TokenType.FALSE),
	STRING ("\"", "\"", "\\\"",   TokenType.STRING, true),
	CHAR   ("'",    "'",  "\\'",  TokenType.CHAR,   true),

	//int
	INT(
		new String[]{"+","-","0","1","2","3","4","5","6","7","8","9","0"},
		DIGITS, null, null, null, TokenType.INT),

	//float
	FLOAT(
		new String[]{".","+","-","0","1","2","3","4","5","6","7","8","9","0"},
		new String[]{".","0","1","2","3","4","5","6","7","8","9","0"},
		new String[]{"."},
		new String[]{"f"},
		null,
		TokenType.FLOAT),

	//symbol
	SYMBOL(
		LETTERS, ALPHANUM,
		null, null, null,
		TokenType.SYMBOL),

	;

	private final String[] from;
	private final String[] contains;
	private final String[] one_of;
	private final String[] until;
	private final String[] unless;
	private final TokenType produces;
	private final boolean includes_until;

	LexicalRule(
		String[] from,
		String[] contains,
		String[] one_of,
		String[] until,
		String[] unless,
		TokenType produces,
		boolean includes_until
	){
		this.from     = from;
		this.contains = contains;
		this.one_of   = one_of;
		this.until    = until;
		this.unless   = unless;
		this.produces = produces;
		this.includes_until = includes_until;
	}

	LexicalRule(
		String[] from,
		String[] contains,
		String[] one_of,
		String[] until,
		String[] unless,
		TokenType produces
	){
		this(from, contains, one_of, until, unless, produces, false);
	}

	LexicalRule(
		String from, String until, String unless,
		TokenType produces, boolean includes_until
	){
		this(
			new String[]{from}, null, null,
			new String[]{until},
			new String[]{unless}, produces, includes_until);
	}

	LexicalRule(String from, String until, String unless, TokenType produces){
		this(from, until, unless, produces, false);
	}

	LexicalRule(String from, String[] until, TokenType produces){
		this(new String[]{from}, null, null, until, null, produces);
	}

	LexicalRule(String from, String until, TokenType produces){
		this(new String[]{from}, null, null, new String[]{until}, null, produces);
	}

	LexicalRule(String symbol, TokenType produces){
		this(new String[]{symbol}, null, null, null, null, produces);
	}

	LexicalRule(Operator o, TokenType produces){
		this(o.symbol(), produces);
	}

	public String[]  from()     { return from;     }
	public String[]  contains() { return contains; }
	public String[]  one_of()   { return one_of;   }
	public String[]  until()    { return until;    }
	public String[]  unless()   { return unless;   }
	public TokenType produces() { return produces; }

	public boolean is_single_symbol(){
		return from     != null
			&& until    == null
			&& contains == null
			&& unless   == null
			&& one_of   == null;
	}

	public boolean is_finished(StringBuilder buffer){
		if(is_single_symbol()) return true;


		//TODO:
		return true;
	}

	public void force_finish(StringBuilder buffer){
		if(is_finished(buffer)) return;

		switch(this){
			//TODO: not sure..
			case STRING -> throw new MissingCloseDoubleQuoteException();
			case CHAR   -> throw new MissingCloseSingleQuoteException();
			default     -> {}
		}
	}

	//static

	static final private int FROM_MAX_SIZE;
	static final HashMap<String, LexicalRule> starting_strings;

	static {
		starting_strings = new HashMap<>();
		int from_max_size = 0;

		for(final var rule : values()){
			for(final var from : rule.from){
				starting_strings.put(from, rule);
			}

			if(from_max_size < rule.from().length){
				from_max_size = rule.from().length;
			}
		}
		FROM_MAX_SIZE = from_max_size;

	}

	static public LexicalRule by_starting_string(String str){
		// finds all rules that apply,
		// if more than one does, return null
		// if only one applies, return it

		// if the str is longer than FROM_MAX_SIZE, throw error!!!!!!!

//		final var str = source.substring(offset, FROM_MAX_SIZE);
//		starting_strings.get(str);
		return null;
	}

}
