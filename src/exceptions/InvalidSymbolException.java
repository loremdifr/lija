package exceptions;

public class InvalidSymbolException extends BaseException{

	public InvalidSymbolException(){
		super("This symbol does not exist.");
	}

	@Override
	public String toString(){
		return "Invalid Symbol";
	}
}
