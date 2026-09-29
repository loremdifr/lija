import exceptions.SyntaxErrorException;
import types.*;

public class Evaluator{

	public LispType evaluate(
		LispType lisp_type,
		Env env
	) throws SyntaxErrorException{
		return switch(lisp_type){
			case LispSymbolType s -> env.get(s);
			case LispListType l when l.isEmpty() -> l;
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType k
			&& k.value() == Keyword.VAR -> {
				l.popFront(); //remove the first
				final var a = l.popFront();
				final var b = l.popFront();
				if(a instanceof LispSymbolType symbol){
					env.defineSymbol(symbol, b);
					yield new LispTrueType(a.token());
				}
				throw new SyntaxErrorException(
					"The first argument of `var` should be a Symbol.",
					a.token().from(),
					a.token().to()
				);
			}
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType k -> {
				//TODO: implement
				throw new SyntaxErrorException(
					"This is an unimplemented reserved keyword, you can't use it. sorry!",
					k.token().from(),
					k.token().to()
				);
			}
			case LispListType l -> {
				//evaluate
				l = l.map(l_type -> evaluate(l_type, env));
				if(l.getFirst() instanceof LispFunctionType first){
					yield first.apply(
						env,
						first.token(),
						//wild ass syntax tbh:
						l.exceptTheFirstOne().toArray(LispType[]::new)
				);
				}
				yield l;
			}
			default -> lisp_type;
		};
	}

}
