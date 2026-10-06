package namespaces;

import types.LambdaFunction;

import java.util.HashMap;
import java.util.Map;

public abstract class BaseNamespace{

	protected final Map<String, LambdaFunction> defs;

	public BaseNamespace(){
		this.defs = new HashMap<>();
	}

	public Map<String, LambdaFunction> defs(){
		return this.defs;
	}

}
