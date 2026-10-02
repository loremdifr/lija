import exceptions.SyntaxErrorException;
import exceptions.TypeMismatchException;
import types.*;

public class Evaluator{

	public BaseType evaluate(
		BaseType lisp_type,
		Env env
	) throws SyntaxErrorException{
		return switch(lisp_type){
			case SymbolType s -> env.get(s);
			case ListType l when l.isEmpty() -> l;
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.VAR -> {
				defineSymbols(env, l.exceptTheFirstOne());
				yield new TrueType(l.token());

			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.SCOPE -> {
				final var new_env  = new Env(env);
				final var bindings = l.get(1);
				final var result   = l.get(2);

				//define bindings in the new scope
				if(bindings instanceof ListType b){
					defineSymbols(new_env, b);
				}
				yield evaluate(result, new_env);
				//TODO: throw when wrong number of args?
				//TODO: throw when both are not lists?
			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.FUNC -> {
				final var a = l.get(1);
				final var b = l.get(2);

				if(a instanceof ListType params
				&& b instanceof ListType fn_body){
					yield new FunctionType(
						l.token(),
						(fn_env, token, fn_args) -> evaluate(
							fn_body,
							new Env(
								fn_env,
								params,
								new ListType(token, fn_args)
							)
						)
					);
				}
				throw new SyntaxErrorException(
					"Both arguments of `func` must be lists.",
					l.token().from(),
					l.token().to()
				);

			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.DO -> {
				// evaluate all params in the list and return the last one
				final var params_list = l.exceptTheFirstOne();
				if(params_list.isEmpty()) yield new NullType(l.token());
				for(var asd : params_list.exceptTheLastOne()){
					evaluate(asd, env);
				}
				yield evaluate(params_list.getLast(), env);
			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w
			&& w.value() == ReservedWord.IF -> {
				final var params_list = l.exceptTheFirstOne();
				if(params_list.size() < 2){
					throw new SyntaxErrorException(
						"`if` requires at least two arguments (if condition case_true case_false)",
						l.getFirst().token().from(), l.getFirst().token().to()
					);
				}
				final var condition   = params_list.get(0);
				final var case_true   = params_list.get(1);
				final var case_false  = params_list.size() < 2
					? new NullType(params_list.token())
					: params_list.get(2);

				if(isTruthy(evaluate(condition, env))){
					yield evaluate(case_true, env);
				}else{
					yield evaluate(case_false, env);
				}
			}
			case ListType l
			when l.getFirst() instanceof ReservedWordType w -> {
				throw new SyntaxErrorException(
					"This is an unimplemented reserved keyword, you can't use it. sorry!",
					w.token().from(),
					w.token().to()
				);
			}
			case ListType l -> {
				//evaluate all members
				l = l.map(l_type -> evaluate(l_type, env));
				//if the first one is a function apply it
				//TODO: we need some sort of mechanism to know when an error comes from a token
				//      and be able to map it to the value that originated it
				///     i ithink we need to store the token in the exceptions instead maybe?
				if(l.getFirst() instanceof FunctionType first){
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


	private boolean isTruthy(BaseType lisp_type){
		return switch(lisp_type){
			case FalseType _   -> false;
			case NullType _    -> false;
			case ListType l    -> !l.isEmpty();
			case IntegerType i -> i.value() != 0;
			case FloatType f   -> f.value() != 0.0;
			case StringType s  -> !s.value().isEmpty();
			default                -> true;
		};
	}

	//TODO: should this go somewhere else?
	private void defineSymbols(
		Env env,
		ListType bindings
	) throws SyntaxErrorException{
		try{
			bindings.toMap().forEach((a, b) -> {
				//TODO: throw when b does not exist, which happens with odd number of args
				if(a instanceof SymbolType symbol){
					env.defineSymbol(symbol, evaluate(b, env));
				}else{
					throw new SyntaxErrorException(
						"This argument should be a Symbol.",
						a.token().from(),
						a.token().to()
					);
				}
			});
		}catch(IndexOutOfBoundsException e){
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
