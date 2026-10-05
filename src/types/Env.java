package types;

import exceptions.InvalidSymbolException;
import exceptions.SyntaxErrorException;
import tokenization.SourcePos;
import tokenization.SourceSpan;
import tokenization.Token;
import tokenization.TokenType;

import javax.xml.transform.Source;
import java.util.HashMap;

public class Env{

	final private HashMap<SymbolType, BaseType> defs;
	final private Env outer;

	public Env(Env outer){
		super();
		this.outer = outer;
		this.defs = new HashMap<>();
	}

	public Env(
		Env outer,
		ListType params,
		ListType args
	) throws SyntaxErrorException, IndexOutOfBoundsException{
		this(outer);

		// bind the params to args
		for(int i = 0; i < params.size(); i++){
			final var param = params.get(i);
			final var value = args.get(i); // TODO: throw?
			if(param instanceof SymbolType symbol){
				defineSymbol(symbol, value);
			}else{
				throw new SyntaxErrorException(
					"This should be a Symbol.",
					param.token().span()
				);
			}
		}
	}

	public void defineSymbol(
		SymbolType symbol,
		BaseType value
	){
		this.defs.put(symbol, value);
	}


	public void defineFunction(
		SymbolType symbol,
		LambdaFunction fn
	){

		this.defs.put(symbol, new FunctionType(symbol.token(), fn));
	}

	public void defineCoreFunction(
		String symbol,
		LambdaFunction fn
	){
		defineFunction(new SymbolType(
			new Token(
				symbol,
				TokenType.SYMBOL,
				new SourceSpan(
					new SourcePos(0,0),
					new SourcePos(0,0)
				)
			)
		), fn);
	}

	public BaseType get(
		SymbolType key
	) throws InvalidSymbolException{
		var curr_env = this;
		while(curr_env != null){
			var val = curr_env.defs.get(key);
			if(val != null) return val;
			curr_env = curr_env.outer;
		}
		throw new InvalidSymbolException(key.token().span());
	}

}
