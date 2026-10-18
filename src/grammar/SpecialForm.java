package grammar;

import java.util.HashMap;
import java.util.Map;

public enum SpecialForm{
	//TODO: we probably want a minimal set of these
	//      to keep the evaluator lean

	CONST("const"), //TODO: decide which ones to allow
	LET("let"),
	VAR("var"),

	SCOPE("scope"),
	IF("if"),
	DO("do"),

	//lambdas
	LAMBDA_FUNCTION("lambda_function"),
	LAMBDA_TYPE("lambda_type"),
	FUNCTION("fun"), //TODO: move this to the core package instead
	TYPE("type"),    //TODO: move this to the core package instead

	//meta
	LITERAL("lit"),   //quote/quasiquote
	INSERT("ins"),    //unquote
	SPREAD("spread"), //unquote splicing

	//references
	REF("ref"),
	DEREF("deref"),
	;

	final private String expected_token;

	SpecialForm(final String expected_token){
		this.expected_token = expected_token;
	}

	public String getExpectedToken(){
		return expected_token;
	}

	// map for easier and faster matching

	final private static Map<String, SpecialForm> from_string_map;

	static {
		from_string_map = new HashMap<>();
		for(final var reserved_word : values()){
			from_string_map.put(reserved_word.expected_token, reserved_word);
		}
	}

	public static SpecialForm from_string(final String str){
		return from_string_map.get(str);
	}


}
