package com.darwinsys.locks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

import com.darwinsys.locks.SingleAppInstanceLock;

public class SingleAppInstanceLockDemo {
    	/** Demonstrate the use of the SingleAppInstanceLock, which makes sure there's but
	 * a single instance of your app running at a time. Second and subsequent app runs
	 * (while the first is still running) get sent a message to open the named file.
	 * @param args The command line args, typically a single filename.
	 * @throws IOException
	 */
	public static void main(String[] args) throws IOException {
		// XXX Move to Demo class
		final String MAILBOX_FILENAME = "SingleInstanceDemo";
		String[] fileNames = {"abc.txt", "def.txt", "ghi.txt"};
		int i = 0;

		// Set up a Consumer "callback" like this, to do the work you need, such
		// as opening the file named in "message" in a new window.
		Consumer<String> opener = (message) -> {
			final Path path = Path.of(message);
            System.out.println("Would open file " + path);
        };

		if (SingleAppInstanceLock.lockInstance(MAILBOX_FILENAME, "abc.txt", opener)) {
			System.out.println( "We're first! Holding the SingleAppInstanceLock");
		} else {
			try {
				System.out.println("Another instance running");
				final Path mailboxPath = Path.of(SingleAppInstanceLock.MAILBOX_DIR_PATH, MAILBOX_FILENAME);
				for (String fname : fileNames) {
					Files.writeString(mailboxPath, fileNames[i++ % fileNames.length]);
					System.out.println("Wrote " + Files.size(mailboxPath) + " bytes to " + mailboxPath);
					Thread.sleep(100);
				}
			} catch (Exception ex) {
				System.err.println(ex);
			}
		}
	}
}
