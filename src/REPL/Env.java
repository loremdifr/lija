package REPL;

import etc.FunctionSignature;
import exceptions.InvalidSymbolException;
import exceptions.SyntaxErrorException;
import values.Value.*;
import values.*;

import java.util.HashMap;

public class Env{

	final private HashMap<String, Value> defs;
	final private HashMap<String, HashMap<String, FunctionValue>> fn_defs;
	final private Env outer;

	public Env(Env outer){
		super();
		this.outer   = outer;
		this.defs    = new HashMap<>();
		this.fn_defs = new HashMap<>();
	}

	public Env(
		Env outer,
		ListValue params,
		ListValue args
	) throws SyntaxErrorException, IndexOutOfBoundsException{
		this(outer);

		// bind the params to args
		for(int i = 0; i < params.size(); i++){
			final var param = params.get(i);
			final var value = args.get(i); // TODO: throw?
			if(param instanceof SymbolValue symbol){
				define_symbol(symbol.value(), value);
			}else{
				//TODO: better named exception
				throw new SyntaxErrorException(
					"This should be a Symbol."
				);
			}
		}
	}

	public void define_symbol(
		String symbol,
		Value value
	){
		if(value instanceof FunctionValue function_type){
			var signatures = fn_defs.getOrDefault(
				symbol, new HashMap<>()
			);
			signatures.put(function_type.signature().toString(), function_type);
			this.fn_defs.put(symbol, signatures);
		}
		this.defs.put(symbol, value);
	}

	//TODO: this wont match any function!
	//      because things are registered with signature: printf(x:int):void
	//      instead we should have a tree maybe?
	//      function_defs -> symbol -> signatures?

	public Value get_symbol(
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

	public Value get_function(
		String key,
		FunctionSignature signature
	) throws InvalidSymbolException{
		return get_symbol(
			key + signature.toString()
		);
	}
}
