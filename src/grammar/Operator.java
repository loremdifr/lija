package grammar;

import java.util.HashMap;
import java.util.Map;

public enum Operator{

	ADD("+", "add"),
	SUBTRACT("-", "sub"),
	MULTIPLY("*", "mul"),
	DIVIDE("/", "div"),
	MODULO("%", "mod"),
	IS_EQUAL("==", "eq"),
	IS_NOT_EQUAL("!=", "neq"),
	IS_LESS("<", "lt"),
	IS_LESS_OR_EQUAL("<=", "lte"),
	IS_GREATER(">", "gt"),
	IS_GREATER_OR_EQUAL(">=", "gte"),
	AND("&&", "and"),
	OR("||", "or"),
	NOT("!", "not")
	;

	private final String symbol;
	private final String expands_to;

	Operator(String symbol, String expands_to){
		this.symbol = symbol;
		this.expands_to = expands_to;
	}

	public String symbol(){ return this.symbol; }
	public String expands_to(){ return this.expands_to; }

	// map for easier and faster matching
	//TODO: shouldn't i be using an enum map instead in all these?
	final private static Map<String, Operator> from_string_map;

	static {
		from_string_map = new HashMap<>();
		for(final var operator : values()){
			from_string_map.put(operator.symbol(), operator);
			from_string_map.put(operator.expands_to(), operator);
		}
	}

	public static Operator from_string(final String str){
		return from_string_map.get(str);
	}
}
