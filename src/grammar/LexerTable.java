package grammar;

import tokenization.Token;
import tokenization.TokenType;

import java.util.HashMap;

public class LexerTable{

	public interface Rule{}
	record StaticRule(String symbol) implements Rule{}
	record SymbolRule(String[] from, String[] contains) implements Rule{}
	record FunctionRule() implements Rule{}
	record RangeRule(
		String from, String until, String escape_char, boolean nests
	) implements Rule{}

	record NumericRule(
		String prefix,
		String separator,
		String fraction,
		String exponent,
		String suffixes
	) implements Rule{}


	static HashMap<Rule, TokenType> rules;

	static{
		rules = new HashMap<>();

		final var sign        = new String[]{"", "+", "-"};
		final var digits      = new String[]{}; //TODO:
		final var letters     = new String[]{}; //TODO:
		final var alnum       = new String[]{}; //TODO:
		final var whitespaces = new String[]{}; //TODO:

		//whitespce
		add_symbol(TokenType.WHITESPACE, whitespaces, whitespaces);

		//token separators

		add_static(TokenType.SEPARATOR_COMMA,     ",");
		add_static(TokenType.SEPARATOR_SEMICOLON, ";");

		//TODO: dot token?

		//comments
		add_range(TokenType.COMMENT_LINE, "//", "\n", null, true);
		add_range(TokenType.COMMENT_BLOCK, "/*", "*/", null, true);
//		COMMENT_FORM ("/#", WHITESPACES, TokenType.COMMENT_FORM),

		//enclosers
		add_static(TokenType.PARENS_OPEN,   "(");
		add_static(TokenType.PARENS_CLOSE,  ")");
		add_static(TokenType.BRACKET_OPEN,  "[");
		add_static(TokenType.BRACKET_CLOSE, "]");
		add_static(TokenType.BRACE_OPEN,    "{");
		add_static(TokenType.BRACE_CLOSE,   "}");

		//operators
		add_static(TokenType.OPERATOR_ADD, Operator.ADD.symbol());
		add_static(TokenType.OPERATOR_SUB, Operator.SUBTRACT.symbol());
		add_static(TokenType.OPERATOR_MUL, Operator.MULTIPLY.symbol());
		add_static(TokenType.OPERATOR_DIV, Operator.DIVIDE.symbol());
		add_static(TokenType.OPERATOR_MOD, Operator.MODULO.symbol());
		add_static(TokenType.OPERATOR_AND, Operator.AND.symbol());
		add_static(TokenType.OPERATOR_OR , Operator.OR.symbol());
		add_static(TokenType.OPERATOR_NOT, Operator.NOT.symbol());
		add_static(TokenType.OPERATOR_GT , Operator.IS_GREATER.symbol());
		add_static(TokenType.OPERATOR_GTE, Operator.IS_GREATER_OR_EQUAL.symbol());
		add_static(TokenType.OPERATOR_LT , Operator.IS_LESS.symbol());
		add_static(TokenType.OPERATOR_LTE, Operator.IS_LESS_OR_EQUAL.symbol());
		add_static(TokenType.OPERATOR_EQ , Operator.IS_EQUAL.symbol());
		add_static(TokenType.OPERATOR_NEQ, Operator.IS_NOT_EQUAL.symbol());


		//literals for primitive types
		add_static(TokenType.NULL, "null");
		add_static(TokenType.TRUE, "true");
		add_static(TokenType.FALSE, "false");
		add_range(TokenType.STRING, "\"", "\"", "\\", false);
		add_range(TokenType.CHAR, "'", "'", "\\", false);

		//int
		add_num(TokenType.INT, "@sign", "@digits");

		//floats
		add_num(TokenType.FLOAT, "@sign", "@digits", ".", "@digits");
		add_num(TokenType.FLOAT, "@sign", ".", "@digits");
		add_num(TokenType.FLOAT, "@sign", "@digits", ".");

		add_num(TokenType.FLOAT, "@sign", "@digits", ".", "@digits", "f");
		add_num(TokenType.FLOAT, "@sign", ".", "@digits", "f");
		add_num(TokenType.FLOAT, "@sign", "@digits", ".", "f");

		//symbol
		add_symbol(TokenType.SYMBOL, letters, alnum);
	}

	static public void add_static(TokenType emits, String symbol){
		//TODO:
	}

	static public void add_symbol(
		TokenType emits, String[] from, String[] contains
	){
		//TODO:
	}

	static public void add_range(
		TokenType emits,
		String from,
		String until,
		String escape_char,
		boolean nests
	){
		//TODO:
	}

	static public void add_num(TokenType emits, String ...pattern){
		//TODO:
	}

	static public void add_fn(){
		//TODO:
	}



}
