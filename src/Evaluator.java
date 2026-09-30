import exceptions.SyntaxErrorException;
import types.*;

import java.util.NoSuchElementException;

public class Evaluator{

	public LispType evaluate(
		LispType lisp_type,
		Env env
	) throws SyntaxErrorException{
		return switch(lisp_type){
			case LispSymbolType s -> env.get(s);
			case LispListType l when l.isEmpty() -> l;
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType w
			&& w.value() == ReservedWord.VAR -> {
				defineSymbols(env, l.exceptTheFirstOne());
				yield new LispTrueType(l.token());

			}
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType w
			&& w.value() == ReservedWord.SCOPE -> {
				l.popFront(); //remove reserved word from the list
				final var new_env  = new Env(env);
				final var bindings = l.popFront();
				final var result   = l.popFront();

				//define bindings in the new scope
				if(bindings instanceof LispListType b){
					defineSymbols(new_env, b);
				}
				yield evaluate(result, new_env);
				//TODO: throw when wrong number of args?
				//TODO: throw when both are not lists?
			}
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType w
			&& w.value() == ReservedWord.FUNC -> {
				l.popFront(); //remove reserved word from the list
				final var a = l.popFront();
				final var b = l.popFront();

				if(a instanceof LispListType params
				&& b instanceof LispListType fn_body){
					yield new LispFunctionType(
						l.token(),
						(fn_env, token, fn_args) -> evaluate(
							fn_body,
							new Env(fn_env, params, new LispListType(token, fn_args))
						)
					);
				}
				throw new SyntaxErrorException(
					"Both arguments of `func` must be lists.",
					l.token().from(),
					l.token().to()
				);

			}
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType w
			&& w.value() == ReservedWord.DO -> {
				l.popFront(); //remove reserved word from the list
				if(l.isEmpty()) yield new LispNullType(l.token());
				while(l.size() > 1) evaluate(l.popFront(), env);
				yield evaluate(l.popFront(), env);
			}
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType w
			&& w.value() == ReservedWord.IF -> {
				l.popFront(); //remove reserved word from the list
				if(l.size() < 2){
					throw new SyntaxErrorException(
						"`if` requires at least two arguments (if condition case_true case_false)",
						l.token().from(), l.token().to()
					);
				}
				final var condition  = l.popFront();
				final var case_true  = l.popFront();
				final var case_false = l.isEmpty()
					? new LispNullType(l.token())
					: l.popFront();

				if(isTruthy(evaluate(condition, env))){
					yield evaluate(case_true, env);
				}else{
					yield evaluate(case_false, env);
				}
			}
			case LispListType l
			when l.getFirst() instanceof LispReservedWordType w -> {
				throw new SyntaxErrorException(
					"This is an unimplemented reserved keyword, you can't use it. sorry!",
					w.token().from(),
					w.token().to()
				);
			}
			case LispListType l -> {
				//evaluate
				l = l.map(l_type -> evaluate(l_type, env));
				if(l.getFirst() instanceof LispFunctionType first){
					yield first.apply(
						env,
						first.token(),
						l.exceptTheFirstOne().toArray()
				);
				}
				yield l;
			}
			default -> lisp_type;
		};
	}


	private boolean isTruthy(LispType lisp_type){
		return switch(lisp_type){
			case LispFalseType _   -> false;
			case LispNullType _     -> false;
			case LispListType l    -> !l.isEmpty();
			case LispIntegerType i -> i.value() != 0;
			case LispFloatType f   -> f.value() != 0.0;
			case LispStringType s  -> !s.value().isEmpty();
			default                -> true;
		};
	}

	private void defineSymbols(
		Env env,
		LispListType bindings
	) throws SyntaxErrorException{
		while(!bindings.isEmpty()){
			try{
				final var a = bindings.popFront();
				final var b = bindings.popFront();
				//TODO: throw when b does not exist, which happens with odd number of args
				if(a instanceof LispSymbolType symbol){
					env.defineSymbol(symbol, evaluate(b, env));
				}else{
					throw new SyntaxErrorException(
						"This argument should be a Symbol.",
						a.token().from(),
						a.token().to()
					);
				}
			}catch(NoSuchElementException e){
				//TODO: ideally we would point to the symbol missing its value
				//      but at this point we've already extracted it into "a" above
				throw new SyntaxErrorException(
					"List of definitions must contain an even number of elements.",
					bindings.token().from(),
					bindings.token().to()
				);
			}
		}
	}

}
