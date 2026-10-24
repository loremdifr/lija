package grammar;

import exceptions.SyntaxErrorException;
import tokenization.TokenType;


import java.util.*;

public class LexerTable{

	private enum RuleStatus {MATCHES, COULD_MATCH, CANNOT_MATCH}

	record PatternPart(Set<String> allowed, boolean many, boolean optional){
		PatternPart(Set<String> allowed, boolean many){
			final var cleaned_allowed = new HashSet<>(allowed);
			cleaned_allowed.remove("");
			this(cleaned_allowed, many, allowed.contains(""));
		}
	}

	//types

	public sealed interface Rule permits
		StaticRule,
		SymbolRule,
		FunctionRule,
		RangeRule,
		PatternRule
	{
		TokenType emits();
		int priority();
	}

	record StaticRule  (TokenType emits, int priority, String symbol                                               ) implements Rule{}
	record SymbolRule  (TokenType emits, int priority, Set<String> from, Set<String> contains                      ) implements Rule{}
	record PatternRule (TokenType emits, int priority, ArrayList<PatternPart> pattern                              ) implements Rule{}
	record RangeRule   (TokenType emits, int priority, String from, String until, String escape_char, boolean nests) implements Rule{}

	//TODO: this is for defining rules manually
	record FunctionRule(TokenType emits, int priority) implements Rule{}


	//rules
	static HashSet<Rule> rules;

	//pre-defined patterns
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

		// DEFINED RULES -------------------------------------------------------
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
		add_range(TokenType.COMMENT_FORM,  "/#", " ",  null, true);
		add_range(TokenType.COMMENT_FORM,  "/#", "\n", null, true);
		add_range(TokenType.COMMENT_FORM,  "/#", "\t", null, true);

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
		//TODO: grab the values from somewhere else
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
		rules.add(new StaticRule(emits, 400, symbol));
	}

	static public void add_symbol(
		TokenType emits, Set<String> from, Set<String> contains
	){
		rules.add(new SymbolRule(emits, 100, from, contains));
	}

	static public void add_range(
		TokenType emits,
		String from,
		String until,
		String escape_char,
		boolean nests
	){
		rules.add(new RangeRule(
			emits, 300, from, until, escape_char, nests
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
		rules.add(new PatternRule(emits, 200, pattern_arr));
	}

	static public void add_fn(){
		//TODO:
	}

	static private RuleStatus pattern_matches(
		ArrayList<PatternPart> pattern,
		String str
	){
		int parts_checked = -1;
		int part_idx = 0;
		int char_idx = 0;

		while(char_idx < str.length()){

			//ensure that if the str stops fitting the pattern, we exit
			if(part_idx >= pattern.size()) return RuleStatus.CANNOT_MATCH;

			final var curr_char = str.substring(char_idx, char_idx+1);
			final var curr_part = pattern.get(part_idx);

			if(curr_part.allowed().contains(curr_char)){
				parts_checked++;
				char_idx++; //next char
				if(!curr_part.many()){
					// only one of this allowed,
					// forcefully advance to the next part
					part_idx++;
					continue;
				}
			}else{
				if(!curr_part.optional() && parts_checked < part_idx){
					//if the part is not optional, fail the match
					return RuleStatus.CANNOT_MATCH;
				}

				//advance to next part and check again
				part_idx++;
			}
		}

		return parts_checked >= pattern.size()
			? RuleStatus.MATCHES
			: RuleStatus.COULD_MATCH;
	}

	static private RuleStatus range_matches(RangeRule rule, String str){
		final var from        = rule.from();
		final var until       = rule.until();
		final var escape_char = rule.escape_char();
		final var nests       = rule.nests(); //TODO:
		int nested_times = 0;

		if(!str.startsWith(from)) return RuleStatus.CANNOT_MATCH;

		// check length becuase otherwise a single quote matches as a string
		if(str.length() < from.length() + until.length()){
			return RuleStatus.COULD_MATCH;
		}

		//escape all characters
		final var escaped = new StringBuilder();
		for(int i = from.length(); i < str.length(); i++){

			//did we find the until character in the middle?
			if(i + until.length() < str.length()){
				final var maybe_until = str.substring(i, i+until.length());
				if(maybe_until.equals(until)) return RuleStatus.CANNOT_MATCH;
			}

			final var curr_char = str.substring(i, i+1);
			if(curr_char.equals(escape_char)){
				i++; //escape next char
			}else{
				escaped.append(curr_char);
			}
		}

		//if after escaping, ends with "until", then it matches!
		if(escaped.toString().endsWith(until)) return RuleStatus.MATCHES;

		//haven't seen the final until yet
		return RuleStatus.COULD_MATCH;
	}

	static private RuleStatus symbol_matches(SymbolRule rule, String str){
		for(var f : rule.from()){
			//check starts with any of the options
			if(!str.startsWith(f)) continue;

			//remove the starter, check all other
			final var other_chars = str.replaceFirst(f, "");
			for(int i = 0; i < other_chars.length(); i++){
				final var curr_char = other_chars.substring(i, i+1);
				if(!rule.contains().contains(curr_char)){
					return RuleStatus.CANNOT_MATCH;
				}
			}

			//all characters pass
			return RuleStatus.MATCHES;
		}

		//did not start with anything expected
		return RuleStatus.CANNOT_MATCH;
	}

	static private RuleStatus static_matches(StaticRule rule, String str){
		final var expected = rule.symbol();
		if(str.equals(expected))              return RuleStatus.MATCHES;
		if(str.length() > expected.length())  return RuleStatus.CANNOT_MATCH;
		if(str.startsWith(expected))          return RuleStatus.COULD_MATCH;
		return RuleStatus.CANNOT_MATCH;
	}

	static private RuleStatus rule_matches(Rule rule, String str){
		return switch(rule){
			case StaticRule  r -> static_matches(r, str);
			case RangeRule   r -> range_matches(r, str);
			case PatternRule r -> pattern_matches(r.pattern(), str);
			case SymbolRule  r -> symbol_matches(r, str);
			case FunctionRule _ ->
				throw new SyntaxErrorException("Not implemented"); // TODO:
		};
	}

	static public ArrayList<TokenType> matching_rules(String str){
		// given a string, outputs a list of which rules could match it

		var matching_rules = new ArrayList<TokenType>();

		for(var rule : rules){
			if(matching_rules.contains(rule.emits())) continue;
			final var status = rule_matches(rule, str);
			if(status != RuleStatus.CANNOT_MATCH){
				matching_rules.add(rule.emits());
			}
		}

		return matching_rules;
	}

	static public TokenType resolve(String str)
	throws NullPointerException{
		var matching_rules = new HashMap<TokenType, Integer>();

		for(var rule : rules){
			if(matching_rules.containsKey(rule.emits())) continue;
			final var status = rule_matches(rule, str);
			if(status == RuleStatus.MATCHES){
				matching_rules.put(rule.emits(), rule.priority());
			}
		}

		//TODO: if no rule matches, this is an error
		if(matching_rules.isEmpty()){
			throw new NullPointerException("FUKJC YOU");
		}

		//if more than one rule matches, sort by priority
		var winner = matching_rules.entrySet().iterator().next();
		for(var entry : matching_rules.entrySet()){
			if(entry.getValue() > winner.getValue()){
				winner = entry;
			}
		}

		return winner.getKey();
	}

}
