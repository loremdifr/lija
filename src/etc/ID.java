package etc;

import java.util.concurrent.atomic.AtomicLong;

public final class ID{

	private static final AtomicLong next_id = new AtomicLong(0);

	public static long next(){
		return next_id.getAndIncrement();
	}
}
