package grammar;

import exceptions.SyntaxErrorException;
import tokenization.TokenType;


import java.util.*;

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
	record SymbolRule(TokenType emits, Set<String> from, Set<String> contains) implements Rule{}
	record FunctionRule(TokenType emits) implements Rule{}
	record RangeRule(
		TokenType emits,
		String from,
		String until,
		String escape_char,
		boolean nests
	) implements Rule{}

	record PatternPart(Set<String> allowed, boolean many, boolean optional){
		PatternPart(Set<String> allowed, boolean many){
			final var cleaned_allowed = new HashSet<>(allowed);
			cleaned_allowed.remove("");
			this(cleaned_allowed, many, allowed.contains(""));
		}
	}
	record PatternRule(
		TokenType emits,
		ArrayList<PatternPart> pattern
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

	static final Set<String> sign;
	static final Set<String> digits;
	static final Set<String> letters;
	static final Set<String> alnum;
	static final Set<String> whitespaces;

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
		whitespaces = Set.of(" ", "\t", "\n", "\r", "\f");
		sign        = Set.of("", "+", "-");
		digits      = Set.of("0", "1", "2", "3", "4", "5", "6", "7", "8", "9");
		letters     = Set.copyOf(tmp_letters);

		tmp_letters.addAll(digits);
		alnum = Set.copyOf(tmp_letters);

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
		TokenType emits, Set<String> from, Set<String> contains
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
		var pattern_arr = new ArrayList<PatternPart>();
		for(var part : pattern){
			final var pattern_part = switch(part){
				case "@sign"        -> new PatternPart(sign,        true);
				case "@digits"      -> new PatternPart(digits,      true);
				case "@letters"     -> new PatternPart(letters,     true);
				case "@alnum"       -> new PatternPart(alnum,       true);
				case "@whitespaces" -> new PatternPart(whitespaces, true);
				default -> new PatternPart(Set.of(part), false);
			};
			pattern_arr.add(pattern_part);
		}
		rules.add(new PatternRule(emits, pattern_arr));
	}

	static public void add_fn(){
		//TODO:
	}

	static private int pattern_matches(ArrayList<PatternPart> pattern, String str){
		int parts_checked = -1;
		int part_idx = 0;
		int i = 0;

		//TODO: fail if the entire pattern doesn't match!
		//      for example 123 should NOT be float,
		//      it should only be float once a . appears (because that part
		//      is NOT optional)

		while(i < str.length()){

			//ensure that if the str stops fitting the pattern, we exit
			if(part_idx >= pattern.size()) return 0;

			final var curr_char = str.substring(i, i+1);
			final var curr_part = pattern.get(part_idx);

			if(curr_part.allowed().contains(curr_char)){
//				parts_checked = part_idx;
				parts_checked++;
				i++; //next char
				if(!curr_part.many()){
					// only one of this allowed,
					// forcefully advance to the next part
					part_idx++;
					continue;
				}
			}else{
				if(!curr_part.optional() && parts_checked < part_idx){
					//if the part is not optional, fail the match
					return 0;
				}

				//advance to next part and check again
				part_idx++;
			}
		}

		return parts_checked >= pattern.size() ? str.length() : 0;
	}

	static private int range_matches(RangeRule rule, String str){
		final var from  = rule.from();
		final var until = rule.until();

		// check length becuase otherwise a single quote matches as a string
		if(str.length() < from.length() + until.length()) return 0;
		if(!str.startsWith(from)) return 0;
		if(!str.endsWith(until)) return 0;

		//check unescaped
		final var escape_char = rule.escape_char();
		final var escaped = new StringBuilder();
		for(int i = 0; i < str.length(); i++){
			final var curr_char = str.substring(i, i+1);
			if(curr_char.equals(escape_char)){
				i++; //escape next char
			}else{
				escaped.append(curr_char);
			}
		}
		return escaped.toString().endsWith(rule.until()) ? str.length() : 0;
	}

	static private int symbol_matches(SymbolRule rule, String str){
		for(var f : rule.from()){
			//check starts with any of the options
			if(!str.startsWith(f)) continue;

			//remove the starter, check all other
			final var other_chars = str.replaceFirst(f, "");
			for(int i = 0; i < other_chars.length(); i++){
				final var curr_char = other_chars.substring(i, i+1);
				if(!rule.contains().contains(curr_char)) return 0;
			}

			//all characters pass
			return str.length();
		}

		//did not start with anything expected
		return 0;
	}

	static private int rule_matches(Rule rule, String str){
		return switch(rule){
			case StaticRule  r -> r.symbol().equals(str) ? str.length() : 0;
			case RangeRule   r -> range_matches(r, str);
			case PatternRule r -> pattern_matches(r.pattern(), str);
			case SymbolRule  r -> symbol_matches(r, str);
			case FunctionRule _,  NumericRule _  ->
				throw new SyntaxErrorException("Not implemented"); // TODO:
		};
	}

	static public HashMap<TokenType, Integer> matching_rules(String str){
		// given a string, outputs a list of which rules match it
		// (and how many chars they match)

		var matched_rules = new HashMap<TokenType, Integer>();

		for(var rule : rules){
			final var matched_chars = rule_matches(rule, str);
			if(matched_chars > 0){
				final var prev_chars = matched_rules.getOrDefault(rule.emits(), 0);
				matched_rules.put(
					rule.emits(),
					matched_chars > prev_chars
						? matched_chars
						: prev_chars
				);
			}
		}

		return matched_rules;
	}

	static public TokenType resolve(HashMap<TokenType, Integer> matched_rules)
	throws NullPointerException{
		//given a set of rules, resolve which one wins

		//TODO: is this even necessesary?
//		final var filtered_rules = new ArrayList<Rule>();
//		for(var rule : rules){
//			if(rule_matches(rule, str)){
//				filtered_rules.add(rule);
//			}
//		}

		// M A X I M A L    M U N C H
		Map.Entry<TokenType, Integer> winner = null;

		for(var entry : matched_rules.entrySet()){
			if(winner == null || winner.getValue() < entry.getValue()){
				winner = entry;
			}
		}
		return Objects.requireNonNull(winner).getKey();

//		return filtered_rules.getFirst().emits();
//		return rules.getFirst().emits();

	}



}
