package grammar;

import exceptions.MissingCloseDoubleQuoteException;
import exceptions.MissingCloseSingleQuoteException;
import exceptions.SyntaxErrorException;
import tokenization.TokenType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static grammar.Expr.*;

//rules to create tokens from strings, used in the Lexer

public enum LexicalRule{

	//whitespce
//	WHITESPACE(WHITESPACES, TokenType.WHITESPACE),

	//token separators
	SEPARATOR_COMMA     (",", TokenType.SEPARATOR_COMMA    ),
	SEPARATOR_SEMICOLON (";", TokenType.SEPARATOR_SEMICOLON),

	//TODO: dot token?

	//comments
	COMMENT_LINE ("//", "\n",        TokenType.COMMENT_LINE),
	COMMENT_BLOCK("/*", "*/",        TokenType.COMMENT_BLOCK, true),
//	COMMENT_FORM ("/#", WHITESPACES, TokenType.COMMENT_FORM),

	//enclosers
	PARENS_OPEN   ("(", TokenType.PARENS_OPEN  ),
	PARENS_CLOSE  (")", TokenType.PARENS_CLOSE ),
	BRACKET_OPEN  ("[", TokenType.BRACKET_OPEN ),
	BRACKET_CLOSE ("]", TokenType.BRACKET_CLOSE),
	BRACE_OPEN    ("{", TokenType.BRACE_OPEN   ),
	BRACE_CLOSE   ("}", TokenType.BRACE_CLOSE  ),

	//operators
	OPERATOR_ADD (Operator.ADD,                 TokenType.OPERATOR_ADD),
	OPERATOR_SUB (Operator.SUBTRACT,            TokenType.OPERATOR_SUB),
	OPERATOR_MUL (Operator.MULTIPLY,            TokenType.OPERATOR_MUL),
	OPERATOR_DIV (Operator.DIVIDE,              TokenType.OPERATOR_DIV),
	OPERATOR_MOD (Operator.MODULO,              TokenType.OPERATOR_MOD),
	OPERATOR_AND (Operator.AND,                 TokenType.OPERATOR_AND),
	OPERATOR_OR  (Operator.OR,                  TokenType.OPERATOR_OR ),
	OPERATOR_NOT (Operator.NOT,                 TokenType.OPERATOR_NOT),
	OPERATOR_GT  (Operator.IS_GREATER,          TokenType.OPERATOR_GT ),
	OPERATOR_GTE (Operator.IS_GREATER_OR_EQUAL, TokenType.OPERATOR_GTE),
	OPERATOR_LT  (Operator.IS_LESS,             TokenType.OPERATOR_LT ),
	OPERATOR_LTE (Operator.IS_LESS_OR_EQUAL,    TokenType.OPERATOR_LTE),
	OPERATOR_EQ  (Operator.IS_EQUAL,            TokenType.OPERATOR_EQ ),
	OPERATOR_NEQ (Operator.IS_NOT_EQUAL,        TokenType.OPERATOR_NEQ),

	//literals for primitive types
	NULL   ("null",               TokenType.NULL),
	TRUE   ("true",               TokenType.TRUE),
	FALSE  ("false",              TokenType.FALSE),
	STRING ("\"", "\"", "\\\"",   TokenType.STRING, true),
	CHAR   ("'",  "'",  "\\'",    TokenType.CHAR,   true),

	//int
//	INT(
//		new String[]{"+","-","0","1","2","3","4","5","6","7","8","9","0"},
//		DIGITS, WHITESPACES, TokenType.INT),

//	//float
//	FLOAT(
//		new String[]{".","+","-","0","1","2","3","4","5","6","7","8","9","0"},
//		new String[]{".","0","1","2","3","4","5","6","7","8","9","0"},
//		new String[]{"."},
//		new String[]{"f"},
//		WHITESPACES,
//		TokenType.FLOAT),

	//symbol
//	SYMBOL(
//		LETTERS,
//		ALPHANUM,
//		new String[]{},
//		WHITESPACES,
//		new String[]{},
//		TokenType.SYMBOL),
//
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
		this.from     = from     == null ? new String[]{} : from;
		this.contains = contains == null ? new String[]{} : contains;
		this.one_of   = one_of   == null ? new String[]{} : one_of;
		this.until    = until    == null ? new String[]{} : until;
		this.unless   = unless   == null ? new String[]{} : unless;
		this.produces = produces; //TODO: throw if null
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
			new String[]{from}, new String[]{}, new String[]{},
			new String[]{until},
			new String[]{unless}, produces, includes_until);
	}

	LexicalRule(String from, String until, String unless, TokenType produces){
		this(from, until, unless, produces, false);
	}

	LexicalRule(String from, String[] until, TokenType produces){
		this(new String[]{from}, new String[]{}, new String[]{}, until, new String[]{}, produces);
	}

	LexicalRule(String[] from, String[] contains, String[] until, TokenType produces){
		this(from, contains, new String[]{}, until, new String[]{}, produces);
	}

	LexicalRule(String from, String until, TokenType produces, boolean includes_until){
		this(new String[]{from}, new String[]{}, new String[]{}, new String[]{until}, new String[]{}, produces, includes_until);
	}

	LexicalRule(String from, String until, TokenType produces){
		this(from, until, produces, false);
	}

	LexicalRule(String[] symbols, TokenType produces){
		this(symbols, new String[]{}, new String[]{}, new String[]{}, new String[]{}, produces);
	}

	LexicalRule(String symbol, TokenType produces){
		this(new String[]{symbol}, new String[]{}, new String[]{}, new String[]{}, new String[]{}, produces);
	}

	LexicalRule(Operator o, TokenType produces){
		this(o.symbol(), produces);
	}

	//TODO: these should all be used?
	public String[]  from()     { return from;     }
	public String[]  contains() { return contains; }
	public String[]  one_of()   { return one_of;   }
	public String[]  until()    { return until;    }
	public String[]  unless()   { return unless;   }

	public boolean includes_until() { return includes_until; }
	public TokenType produces() { return produces; }

	public boolean is_single_symbol(){
		return from.length > 0
			&& until.length    == 0
			&& contains.length == 0
			&& unless.length   == 0
			&& one_of.length   == 0;
	}

	static boolean ends_with_any(String buffer, String[] endings){
		for(var ending : endings){
			if(buffer.endsWith(ending)) return true;
		}
		return false;
	}

	//TODO: this could perform a LOT better if we had state of the buffer as we
	//      append to it, because we could validate as the buffer grows.
	//      not sure if it really matters as we only really validate once we reach
	//      the end.
	public boolean is_finished(String buffer){
		if(is_single_symbol()) return true;
		//TODO: assert() that the starting actually matches!

		if(ends_with_any(buffer, unless)) return false;
		if(!ends_with_any(buffer, until)) return false;

		//validate one_of
		for(final var needle : one_of){
			final var where = buffer.indexOf(needle);
			if(where == -1) continue;

			//check if it's only once!
			final var without_it = buffer.replaceFirst(needle, "");
			if(without_it.contains(needle)){
				//TODO: throw error because it doesn't conform to the rule!
			}
		}

		//validate valid chars
		if(contains.length > 0){
			var remaining = buffer;
			for(final var valid_substr : contains){
				remaining = remaining.replaceAll(valid_substr, "");
			}
			if(!remaining.isEmpty()){
				//TODO: throw error because it contains unexpected characters!
			}
		}

		return true;
	}

	public void force_finish(String buffer){
		if(is_finished(buffer)) return;

		switch(this){
			//TODO: not sure..
			case STRING -> throw new MissingCloseDoubleQuoteException();
			case CHAR   -> throw new MissingCloseSingleQuoteException();
			default     -> {}
		}
	}

	//static

	// NOTE: must map to a set to ensure it doesn't have repeated rules,
	// this is important because we check to see if it has exactly
	// one rule to know if it matched a rule precisely.
	static final HashMap<String, Set<LexicalRule>> by_starting_string;
	static final private int FROM_MAX_SIZE;

	static {
		by_starting_string = new HashMap<>();
		int from_max_size = 0;

		for(final var rule : values()){
			for(final var from : rule.from){
				// every from symbol is broken up into all its smaller
				// versions.
				// for example, true becomes t, tr, tru, and true
				// this is because we can't be sure until all the characters are
				// processed, we need to see at least that 4 characters before
				// we can be sure it's not a boolean and it's just another symbol.

				for(int i = 1; i <= from.length(); i++){
					final var from_substr = from.substring(0, i);
					var rules = by_starting_string.getOrDefault(
						from_substr, new HashSet<>()
					);
					rules.add(rule);
					by_starting_string.put(from_substr, rules);
				}

				if(from_max_size < from.length()){
					from_max_size = from.length();
				}
			}

		}
		FROM_MAX_SIZE = from_max_size;
	}

	/**
	 * returns null if more than one rule applies. call it with a longer String
	 * param to narrow down the possible rules until one applies.
	 * if no rules at all apply, throws syntax error exception.
	 */
	static public LexicalRule by_starting_string(String str)
	throws SyntaxErrorException{
		//TODO: make this smarter by storing the last matched rule somehow?
		if(str.length() > FROM_MAX_SIZE){
			throw new SyntaxErrorException("I don't know about this, boss.");
		}

//		Set<LexicalRule> rules = null;
//		for(var i = str.length(); i > 0; i--){
//			final var try_str = str.substring(0, i);
//			rules = by_starting_string.get(try_str);
//			if(rules != null && !rules.isEmpty()) break;
//		}
		final var rules = by_starting_string.get(str);
		if(rules == null || rules.isEmpty()){
			//throw error, nothing ever matched!
			throw new SyntaxErrorException("Could not match any known syntax.");
		}

		if(rules.size() > 1) return null;
		return rules.toArray(LexicalRule[]::new)[0];
	}

	static public String token_type_to_string(TokenType token_type){
		//TODO:
		return "//TODO:";
	}

}
