package types;

import values.*;
import values.Value.*;

sealed public interface Type permits
	Type.Primitive,
	Type.FunctionType,
	Type.SyntaxType,
	Type.ListType,
	Type.SumType,
	Type.ProductType
{
	enum Primitive implements Type {
		ANY, INT, FLOAT, CHAR, STRING, SYMBOL, BOOL, VOID
	}

	record FunctionType() implements Type {}
	record SyntaxType() implements Type{}
	record ListType() implements Type{}
	record SumType() implements Type {} //TODO:
	record ProductType() implements Type {} //TODO:

	static Type of(Value value){
		return switch(value){
			case CharValue _          -> Primitive.CHAR;
			case BoolValue _          -> Primitive.BOOL;
			case SymbolValue _        -> Primitive.SYMBOL;
			case NullValue _          -> Primitive.VOID;
			case IntValue _           -> Primitive.INT;
			case FloatValue _         -> Primitive.FLOAT;
			case StringValue _        -> Primitive.STRING;
			case FunctionValue f      -> new FunctionType(); //TODO:
			case UserFunctionValue _  -> new FunctionType(); //TODO:
			case ListValue l          -> new ListType(); //TODO:
			case OperatorValue _      -> new SyntaxType(); //TODO:
			case SpecialFormValue _   -> new SyntaxType(); //TOOD:
		};
	}
}
