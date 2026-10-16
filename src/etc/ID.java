package etc;

import java.util.concurrent.atomic.AtomicLong;

//TODO: do i even need this? there's gotta be an ID in the actual objects i can use
public final class ID{

	private static final AtomicLong next_id = new AtomicLong(0);

	public static long next(){
		return next_id.getAndIncrement();
	}
}
