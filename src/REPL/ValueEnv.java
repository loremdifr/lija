package REPL;

import exceptions.InvalidSymbolException;
import exceptions.SyntaxErrorException;
import types.*;

import java.util.HashMap;

public class ValueEnv{

	final private HashMap<String, BaseType> defs;
	final private ValueEnv outer;

	public ValueEnv(ValueEnv outer){
		super();
		this.outer = outer;
		this.defs = new HashMap<>();
	}

	public ValueEnv(
		ValueEnv outer,
		ListType params,
		ListType args
	) throws SyntaxErrorException, IndexOutOfBoundsException{
		this(outer);

		// bind the params to args
		for(int i = 0; i < params.size(); i++){
			final var param = params.get(i);
			final var value = args.get(i); // TODO: throw?
			if(param instanceof SymbolType symbol){
				define_symbol(symbol, value);
			}else{
				//TODO: better named exception
				throw new SyntaxErrorException(
					"This should be a Symbol."
				);
			}
		}
	}

	public void define_symbol(
		SymbolType symbol,
		BaseType value
	){
		if(value instanceof FunctionType function_type){
			this.defs.put(
				symbol.value() + function_type.signature(),
				value
			);
		}else{
			this.defs.put(symbol.value(), value);
		}

	}

	//TODO: this wont match any function!
	public BaseType get_symbol(
		String key
	) throws InvalidSymbolException{
		var curr_env = this;
		while(curr_env != null){
			var val = curr_env.defs.get(key);
			if(val != null) return val;
			curr_env = curr_env.outer;
		}
		throw new InvalidSymbolException();
	}

	public BaseType get_symbol(
		SymbolType key
	) throws InvalidSymbolException{
		return get_symbol(key.value());
	}

	public BaseType get_function(
		SymbolType key,
		FunctionSignature signature
	) throws InvalidSymbolException{
		return get_symbol(
			key.value() + signature.toString()
		);
	}
}
