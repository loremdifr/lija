import types.LambdaFunction;

import java.util.HashMap;
import java.util.Map;

public abstract class LispNamespace{

	protected final Map<String, LambdaFunction> defs;

	public LispNamespace(){
		this.defs = new HashMap<>();
	}

	public Map<String, LambdaFunction> defs(){
		return this.defs;
	}

}
