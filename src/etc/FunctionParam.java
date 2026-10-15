package etc;

import values.Value;

public record FunctionParam(
	String name,
	Class<Value> type
){}
