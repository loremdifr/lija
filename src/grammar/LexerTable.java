package grammar;

import tokenization.Token;
import tokenization.TokenType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class LexerTable{

	public sealed interface Rule permits
		StaticRule,
		SymbolRule,
		FunctionRule,
		RangeRule,
		PatternRule,
		NumericRule {

		TokenType emits();
	}

	record StaticRule(TokenType emits, String symbol) implements Rule{}
	record SymbolRule(TokenType emits, String[] from, String[] contains) implements Rule{}
	record FunctionRule(TokenType emits) implements Rule{}
	record RangeRule(
		TokenType emits,
		String from,
		String until,
		String escape_char,
		boolean nests
	) implements Rule{}

	record PatternRule(
		TokenType emits,
		ArrayList<String[]> pattern
	) implements Rule{}

	record NumericRule(
		TokenType emits,
		String prefix,
		String separator,
		String fraction,
		String exponent,
		String suffixes
	) implements Rule{}


	static HashSet<Rule> rules;

	static final String[] sign;
	static final String[] digits;
	static final String[] letters;
	static final String[] alnum;
	static final String[] whitespaces;

	static{
		var tmp_letters = new HashSet<String>();
		for(
			int codepoint = 0;
			codepoint <= Character.MAX_CODE_POINT;
			codepoint++
		){
			//easier to debug with just a-z
			if(codepoint >= 'a' && codepoint <= 'z'){
				tmp_letters.add(Character.toString(codepoint));
			}
//			if(Character.isLetter(codepoint)){
//				tmp_letters.add(Character.toString(codepoint));
//			}
//			if(Character.isAlphabetic(codepoint))
//			|| Character.isEmojiPresentation(codepoint)){
//				tmp_letters.add(Character.toString(codepoint));
//			}
		}
		tmp_letters.add("_");
		tmp_letters.add("."); //TODO: allowed dot until we add proper modules!


		// init charsets
		whitespaces = new String[]{" ", "\t", "\n", "\r", "\f"};
		sign        = new String[]{"", "+", "-"};
		digits      = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
		letters     = tmp_letters.toArray(String[]::new);

		tmp_letters.addAll(List.of(digits));
		alnum = Collections.unmodifiableSet(tmp_letters).toArray(String[]::new);

		// rules
		rules = new HashSet<>();

		//whitespce
		add_symbol(TokenType.WHITESPACE, whitespaces, whitespaces);

		//token separators

		add_static(TokenType.SEPARATOR_COMMA,     ",");
		add_static(TokenType.SEPARATOR_SEMICOLON, ";");

		//TODO: dot token?

		//comments
		add_range(TokenType.COMMENT_LINE,  "//", "\n", null, true);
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
		add_range(TokenType.CHAR,   "'",  "'",  "\\", false);

		//int
		add_pattern(TokenType.INT, "@sign", "@digits");

		//floats
		add_pattern(TokenType.FLOAT, "@sign", "@digits", ".", "@digits");
		add_pattern(TokenType.FLOAT, "@sign", ".", "@digits");
		add_pattern(TokenType.FLOAT, "@sign", "@digits", ".");

		add_pattern(TokenType.FLOAT, "@sign", "@digits", ".", "@digits", "f");
		add_pattern(TokenType.FLOAT, "@sign", ".", "@digits", "f");
		add_pattern(TokenType.FLOAT, "@sign", "@digits", ".", "f");

		//symbol
		add_symbol(TokenType.SYMBOL, letters, alnum);
	}

	static public void add_static(TokenType emits, String symbol){
		rules.add(new StaticRule(emits, symbol));
	}

	static public void add_symbol(
		TokenType emits, String[] from, String[] contains
	){
		rules.add(new SymbolRule(emits, from, contains));
	}

	static public void add_range(
		TokenType emits,
		String from,
		String until,
		String escape_char,
		boolean nests
	){
		rules.add(new RangeRule(
			emits, from, until, escape_char, nests
		));
	}

	static public void add_pattern(TokenType emits, String ...pattern){
		var pattern_arr = new ArrayList<String[]>();
		for(var part : pattern){
			final var part_arr = switch(part){
				case "@sign"        -> sign;
				case "@digits"      -> digits;
				case "@letters"     -> letters;
				case "@alnum"       -> alnum;
				case "@whitespaces" -> whitespaces;
				default -> new String[]{part};
			};
			pattern_arr.add(part_arr);

		}
		rules.add(new PatternRule(emits, pattern_arr));
	}

	static public void add_fn(){
		//TODO:
	}

//	static public void rule_matches(Rule rule, String str){
//		switch(rule){
//			case NumericRule _ -> {}
//			case StaticRule _ -> {}
//			case SymbolRule _ -> {}
//			case FunctionRule _ -> {}
//			case PatternRule _ -> {}
//			case RangeRule _ -> {}
//		}
//	}

	static public ArrayList<Rule> matching_rules(String str){
		//given a string, outputs a list of which rules match it
		//TODO:
		return new ArrayList<>(){};
	}

	static public TokenType resolve(ArrayList<Rule> rules){
		//given a set of rules, resolve which one wins
		//TODO:
		return TokenType.WHITESPACE;

	}



}
