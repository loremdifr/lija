package grammar;

import tokenization.Token;
import values.Value.SpecialFormValue;

import java.util.HashMap;
import java.util.Map;


//rules to create values from tokens
//and to expand short forms into long forms
public enum SyntacticRule{

	LIST            ("(",  ")",   null),
	LITERAL         ("[",  "]",   SpecialForm.LITERAL),
	SCOPE           ("{",  "}",   SpecialForm.SCOPE),
	INSERT          ("$",   null, SpecialForm.INSERT),
	SPREAD          ("...", null, SpecialForm.SPREAD),
	LAMBDA_TYPE     (":",   null, SpecialForm.LAMBDA_TYPE),
	LAMBDA_FUNCTION ("->",  null, SpecialForm.LAMBDA_FUNCTION),
	;


	private final String start;
	private final String end;
	private final SpecialForm expands_to;

	SyntacticRule(String start, String end, SpecialForm expands_to){
		this.start = start;
		this.end = end;
		this.expands_to = expands_to;
	}

	public String start(){ return start; }
	public String end(){ return end; }
	public SpecialForm expands_to(){ return expands_to; }
	public SpecialFormValue to_type(Token token){
		return new SpecialFormValue(token.str(), expands_to);
	}

	// maps for easier and faster matching

	final private static Map<String, SyntacticRule> from_string_map;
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

	public static SyntacticRule from_string(final String str){
		return from_string_map.get(str);
	}

	public static String matching_pair(String str){
		return matching_pairs.get(str);
	}
}
