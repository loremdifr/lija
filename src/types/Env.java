package types;

import exceptions.InvalidSymbolException;
import exceptions.SyntaxErrorException;
import tokenization.SourcePos;
import tokenization.Token;
import tokenization.TokenType;

import java.util.HashMap;

public class Env{

	final private HashMap<LispSymbolType, LispType> defs;
	final private Env outer;

	public Env(Env outer){
		super();
		this.outer = outer;
		this.defs = new HashMap<>();
	}

	public Env(
		Env outer,
		LispListType params,
		LispListType args
	) throws SyntaxErrorException{
		this(outer);

		// bind the params to args
		while(!params.isEmpty()){
			if(params.getFirst() instanceof LispSymbolType _){
				final var symbol = (LispSymbolType) params.popFront();
				final var value = args.isEmpty()
					? new LispNullType(symbol.token()) : args.popFront();
				defineSymbol(symbol, value);
			}else{
				throw new SyntaxErrorException(
					"This should be a Symbol.",
					params.getFirst().token().from(),
					params.getFirst().token().to()
				);
			}
		}
	}

	public void defineSymbol(
		LispSymbolType symbol,
		LispType value
	){
		this.defs.put(symbol, value);
	}


	public void defineFunction(
		LispSymbolType symbol,
		LambdaFunction fn
	){

		this.defs.put(symbol, new LispFunctionType(symbol.token(), fn));
	}

	public void defineCoreFunction(
		String symbol,
		LambdaFunction fn
	){
		defineFunction(new LispSymbolType(
			new Token(
				symbol,
				TokenType.SYMBOL,
				new SourcePos(0,0),
				new SourcePos(0,0)
			)
		), fn);
	}

	public LispType get(
		LispSymbolType key
	) throws InvalidSymbolException{
		var curr_env = this;
		while(curr_env != null){
			var val = curr_env.defs.get(key);
			if(val != null) return val;
			curr_env = curr_env.outer;
		}
		throw new InvalidSymbolException(
			key.token().from(), key.token().to()
		);
	}

}
