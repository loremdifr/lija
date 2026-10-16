package etc;

//TODO: remove this
public interface NumericType extends ComparableType{
	Float toFloat();
	Integer toInteger();

	@Override
	default boolean equal_to(ComparableType c){
		return switch(c){
			case NumericType n -> toFloat().equals(n.toFloat());
			default -> false;
		};
	}

	@Override
	default int compareTo(ComparableType c){
		return switch(c){
			case NumericType n -> Float.compare(toFloat(), n.toFloat());
			default -> 0;
		};

	}

}
