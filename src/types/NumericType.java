package types;

public interface NumericType extends Comparable<NumericType>{
	Float toFloat();
	Integer toInteger();

	//TODO: This doesn't work...
	default boolean equals(NumericType n){
		return toFloat().equals(n.toFloat());
	}

	@Override
	default int compareTo(NumericType n){
		return Float.compare(toFloat(), n.toFloat());
	}

}
