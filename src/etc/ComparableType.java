package etc;

//TODO: remove this, move logic to the Type System
public interface ComparableType extends Comparable<ComparableType>{

	boolean equal_to(ComparableType c);

}
