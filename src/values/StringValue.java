package values;

import etc.ID;

public record StringValue(
	long id,
	String value
) implements Value{

	public StringValue(String value){
		this(ID.next(), unescape(token_to_str(value)));
	}

	@Override
	public String toString(){
		return escape(value);
	}

	public String toSource(){
		return '"' + escape(value) + '"';
	}

	public String toPrint(){
		return value;
	}

	private static String token_to_str(String token_str){
		final var str = token_str.trim();
		assert(str.charAt(0) == '"');
		assert(str.charAt(str.length() - 1) == '"');
		//remove the quotes:
		return str.substring(1, str.length() - 1);
	}

	private static String unescape(String str){
		var unescaped = new StringBuilder(str.length());
		for(int i = 0; i < str.length(); i++){
			final var curr_char = str.charAt(i);
			if(curr_char != '\\'){
				unescaped.append(curr_char);
				continue;
			}

			if(i + 1 >= str.length()){
				//this is the case when the string has
				// a trailing slash for some reason
				unescaped.append('\\');
				break;
			}

			final var next_char = str.charAt(++i);
			switch(next_char){
				case '\\' -> unescaped.append("\\");
				case '"'  -> unescaped.append("\"");
				case 'n' -> unescaped.append("\n");
				case 't' -> unescaped.append("\t");
				case 'r' -> unescaped.append("\r");
				case 'b' -> unescaped.append("\b");
				case 'f' -> unescaped.append("\f");
				case '0' -> unescaped.append("\0");
				default -> {
					unescaped.append('\\');
					unescaped.append(next_char);
				}
			}
		}

		return unescaped.toString();
	}

	private static String escape(String str){
		var escaped = new StringBuilder(str.length() + 2);
		for(int i = 0; i < str.length(); i++){
			switch(str.charAt(i)){
				case '\\' -> escaped.append("\\\\");
				case '"'  -> escaped.append("\\\"");
				case '\n' -> escaped.append("\\n");
				case '\t' -> escaped.append("\\t");
				case '\r' -> escaped.append("\\r");
				case '\b' -> escaped.append("\\b");
				case '\f' -> escaped.append("\\f");
				case '\0' -> escaped.append("\\0");
				default -> escaped.append(str.charAt(i));
			}
		}

		return escaped.toString();
	}

//	public SymbolType toSymbol(){
//		final var new_token = token();
//		final var stripped_str = token.str().replace("\"", "");
//		final var from = new SourcePos(token.from().line(), token.from().column() + 1);
//		final var to = new SourcePos(token.to().line(), token.to().column() - 1);
//		return new SymbolType(new Token(stripped_str, TokenType.SYMBOL, from, to));
//	}

//	@Override
//	public boolean isEmpty(){ return toString().isEmpty(); }
//
//	@Override
//	public int count(){ return toString().length(); }

}

//
//public final class StringValue implements Value
//	implements ContainerType{
//
//	public StringValue(StringValue str){
//		super(str.value());
//	}
//
//	public StringValue(String token_str){
//		super(unescape(token_to_str(token_str)));
//	}
//
//	@Override
//	public String toString(){
//		return escape(value);
//	}
//
//	@Override
//	public String toSource(){
//		return '"' + escape(value) + '"';
//	}
//
//	@Override
//	public String toPrint(){
//		return value;
//	}
//
//	private static String token_to_str(String token_str){
//		final var str = token_str.trim();
//		assert(str.charAt(0) == '"');
//		assert(str.charAt(str.length() - 1) == '"');
//		//remove the quotes:
//		return str.substring(1, str.length() - 1);
//	}
//
//	private static String unescape(String str){
//		var unescaped = new StringBuilder(str.length());
//		for(int i = 0; i < str.length(); i++){
//			final var curr_char = str.charAt(i);
//			if(curr_char != '\\'){
//				unescaped.append(curr_char);
//				continue;
//			}
//
//			if(i + 1 >= str.length()){
//				//this is the case when the string has
//				// a trailing slash for some reason
//				unescaped.append('\\');
//				break;
//			}
//
//			final var next_char = str.charAt(++i);
//			switch(next_char){
//				case '\\' -> unescaped.append("\\");
//				case '"'  -> unescaped.append("\"");
//				case 'n' -> unescaped.append("\n");
//				case 't' -> unescaped.append("\t");
//				case 'r' -> unescaped.append("\r");
//				case 'b' -> unescaped.append("\b");
//				case 'f' -> unescaped.append("\f");
//				case '0' -> unescaped.append("\0");
//				default -> {
//					unescaped.append('\\');
//					unescaped.append(next_char);
//				}
//			}
//		}
//
//		return unescaped.toString();
//	}
//
//	private static String escape(String str){
//		var escaped = new StringBuilder(str.length() + 2);
//		for(int i = 0; i < str.length(); i++){
//			switch(str.charAt(i)){
//				case '\\' -> escaped.append("\\\\");
//				case '"'  -> escaped.append("\\\"");
//				case '\n' -> escaped.append("\\n");
//				case '\t' -> escaped.append("\\t");
//				case '\r' -> escaped.append("\\r");
//				case '\b' -> escaped.append("\\b");
//				case '\f' -> escaped.append("\\f");
//				case '\0' -> escaped.append("\\0");
//				default -> escaped.append(str.charAt(i));
//			}
//		}
//
//		return escaped.toString();
//	}
//
////	public SymbolType toSymbol(){
////		final var new_token = token();
////		final var stripped_str = token.str().replace("\"", "");
////		final var from = new SourcePos(token.from().line(), token.from().column() + 1);
////		final var to = new SourcePos(token.to().line(), token.to().column() - 1);
////		return new SymbolType(new Token(stripped_str, TokenType.SYMBOL, from, to));
////	}
//
//	@Override
//	public boolean isEmpty(){ return toString().isEmpty(); }
//
//	@Override
//	public int count(){ return toString().length(); }
//
//}
