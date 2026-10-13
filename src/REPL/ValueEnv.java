package REPL;

import exceptions.InvalidSymbolException;
import exceptions.SyntaxErrorException;
import tokenization.*;
import types.*;

import java.util.HashMap;

public class ValueEnv{

	final private HashMap<String, BaseType> defs;
//	final private HashMap<SymbolType, SourceSpan> defs_sources;
	final private ValueEnv outer;

	public ValueEnv(ValueEnv outer){
		super();
		this.outer = outer;
		this.defs = new HashMap<>();
//		this.defs_sources = new HashMap<>();
	}

	public ValueEnv(
		ValueEnv outer,
		ListType params,
		ListType args
	) throws SyntaxErrorException, IndexOutOfBoundsException{
		this(outer);

		//TODO: remove this
		// bind the params to args
		for(int i = 0; i < params.size(); i++){
			final var param = params.get(i);
			final var value = args.get(i); // TODO: throw?
			if(param instanceof SymbolType symbol){
				defineSymbol(symbol, value);
			}else{
				//TODO: better named exception
				throw new SyntaxErrorException(
					"This should be a Symbol."
				);
			}
		}
	}

	public void defineSymbol(
		SymbolType symbol,
		BaseType value
	){
		if(value instanceof FunctionType function_type){
			this.defs.put(
				function_type.signature(symbol.value()),
				value
			);
		}else{
			this.defs.put(symbol.value(), value);
		}

//		this.defs_sources.put(
//			symbol,
//			Reader.get_source_span(symbol)
//		);
	}

	public BaseType get(
		SymbolType key
	) throws InvalidSymbolException{
		var curr_env = this;
		while(curr_env != null){
			var val = curr_env.defs.get(key.value());
			if(val != null) return val;
			curr_env = curr_env.outer;
		}
		throw new InvalidSymbolException();
	}
//
//	public SourceSpan get_source_span(
//		SymbolType key
//	) throws InvalidSymbolException{
//		return defs_sources.get(key);
//	}


}
