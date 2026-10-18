package grammar;

import tokenization.TokenType;

import java.util.Set;

//rules to create tokens from strings
public class LexicalRules{

	record Rule(
		String[] from,
		String[] contains,
		String[] one_of,
		String[] until,
		String[] unless,
		TokenType produces
	){}

//	private static final String[] DIGITS = Expr.digits.toArray();
	private static final String[] WHITESPACES = {" ", "\t", "\n", "\r", "\f"};
	private static final String[] LETTERS;

	static{
		//TODO:
		LETTERS = new String[]{"a"};
	}

	static private final Set<Rule> rules;

	static{
		rules = Set.of(
			new Rule(
				WHITESPACES,
				WHITESPACES,
				null,
				null,
				null,
				TokenType.WHITESPACE
			)
		);
	}

//	SEPARATOR ("."),
//	SEPARATOR (","),
//	SEPARATOR (":"),
//	SEPARATOR (";"),
//
//	OPERATOR_ADD(Operator.ADD.symbol()),
//	OPERATOR_SUB(Operator.SUBTRACT.symbol()),
//	OPERATOR_MUL(Operator.MULTIPLY.symbol()),
//	OPERATOR_DIV(Operator.DIVIDE.symbol()),
//	OPERATOR_MOD(Operator.MODULO.symbol()),
//
//	OPERATOR_LT(Operator.IS_LESS.symbol()),
//	OPERATOR_GT(Operator.IS_GREATER.symbol()),
//	OPERATOR_EQ(Operator.IS_EQUAL.symbol()),
//	OPERATOR_LTE(Operator.IS_LESS_OR_EQUAL.symbol()),
//	OPERATOR_GTE(Operator.IS_GREATER_OR_EQUAL.symbol()),
//	OPERATOR_NEQ(Operator.IS_NOT_EQUAL.symbol()),
//	OPERATOR_NOT(Operator.NOT.symbol()),
//	OPERATOR_AND(Operator.AND.symbol()),
//	OPERATOR_OR(Operator.OR.symbol()),
//
//	COMMENT           ("//", "\n"),
//	COMMENT_BLOCK     ("/*", "*/"),
//	COMMENT_FORM      ("/#", WHITESPACES),
//
//	PARENS_OPEN       ("("),
//	PARENS_CLOSE      (")"),
//	BRACKET_OPEN      ("["),
//	BRACKET_CLOSE     ("]"),
//	BRACE_OPEN        ("{"),
//	BRACE_CLOSE       ("}"),
//
//	LITERAL_STRING    ("\"", "\"", "\\\""),
//	LITERAL_CHAR      ("'",  "'",  "\'"),
//
//	LITERAL_NULL      ("null"),
//	LITERAL_TRUE      ("true"),
//	LITERAL_FALSE     ("false"),
//
//	LITERAL_INT       ({DIGITS, "+", "-"}, DIGITS),
//	LITERAL_FLOAT     ({DIGITS, "+", "-", "."}, {DIGITS, "."}, {"."}, {'f', 'F'}),
//	LITERAL_SYMBOL    ({"_", LETTERS}, {"_", LETTERS, DIGITS}),
//	;
//

}
