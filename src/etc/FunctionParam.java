package etc;

import values.Value;

//TODO: this needs to be split
public record FunctionParam(
	String name,
	Class<Value> type
){}
