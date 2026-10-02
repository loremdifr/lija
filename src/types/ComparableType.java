package types;

public interface ComparableType extends Comparable<ComparableType>{

	boolean equal_to(ComparableType c);

}
