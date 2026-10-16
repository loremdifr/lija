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
		KIND, ANY, INT, FLOAT, CHAR, STRING, SYMBOL, BOOL, VOID
	}

	//TODO: move the signature to here, leave only the param names there.
	record FunctionType() implements Type {}
	record SyntaxType() implements Type{}
	record ListType() implements Type{}
	record SumType() implements Type {} //TODO:
	record ProductType() implements Type {} //TODO:

}
