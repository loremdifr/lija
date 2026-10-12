package grammar;

import tokenization.Token;
import types.ReservedWordType;

import java.util.HashMap;
import java.util.Map;


public enum GrammarRule{

	LIST            ("(",  ")",   null),
	LITERAL         ("[",  "]",   ReservedWord.LITERAL),
	SCOPE           ("{",  "}",   ReservedWord.SCOPE),
	INSERT          ("$",   null, ReservedWord.INSERT),
	SPREAD          ("...", null, ReservedWord.SPREAD),
	LAMBDA_TYPE     (":",   null, ReservedWord.LAMBDA_TYPE),
	LAMBDA_FUNCTION ("->",  null, ReservedWord.LAMBDA_FUNCTION);

	private final String start;
	private final String end;
	private final ReservedWord expands_to;

	GrammarRule(String start, String end, ReservedWord expands_to){
		this.start = start;
		this.end = end;
		this.expands_to = expands_to;
	}

	public String start(){ return start; }
	public String end(){ return end; }
	public ReservedWord expands_to(){ return expands_to; }
	public ReservedWordType to_type(Token token){
		return new ReservedWordType(token, expands_to);
	}

	// maps for easier and faster matching

	final private static Map<String, GrammarRule> from_string_map;
	final private static Map<String, String> matching_pairs;

	static {
		matching_pairs = new HashMap<>();
		from_string_map = new HashMap<>();

		for(final var grammar_rule : values()){
			from_string_map.put(
				grammar_rule.start(),
				grammar_rule
			);

			if(grammar_rule.end != null){
				matching_pairs.put(grammar_rule.start, grammar_rule.end);
				matching_pairs.put(grammar_rule.end, grammar_rule.start);
			}
		}
	}

	public static GrammarRule from_string(final String str){
		return from_string_map.get(str);
	}

	public static String matching_pair(String str){
		return matching_pairs.get(str);
	}
}