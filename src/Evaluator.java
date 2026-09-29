import exceptions.InvalidSymbolException;
import types.*;

public class Evaluator{

	public LispType evaluate(
		LispType lisp_type,
		Env env
	) throws InvalidSymbolException{
		return switch(lisp_type){
			case LispSymbolType s -> env.get(s);
			case LispListType l when l.isEmpty() -> l;
			case LispListType l
			when l.getFirst() instanceof LispKeywordType k
			&& k.value() == Keyword.VAR -> {
				l.popFront(); //remove the first
				final var a = l.popFront();
				final var b = l.popFront();
				if(a instanceof LispSymbolType symbol){
					env.defineSymbol(symbol, b);
					yield new LispTrueType(a.token());
				}
				//TODO: need a syntax error for this?
				throw new IllegalArgumentException("can only define a symbol");
			}
			case LispListType l
			when l.getFirst() instanceof LispKeywordType k -> {
				//TODO:
				throw new IllegalArgumentException("Keyword Not Implemented yet!");
			}
			case LispListType l -> {
				//evaluate
				l = l.map(ltype -> evaluate(ltype, env));
				if(l.getFirst() instanceof LispFunctionType first){
					yield first.apply(
						l.exceptTheFirstOne(),
						env
					);
				}else{
					yield l;
				}
			}
			default -> lisp_type;
		};
	}

}
