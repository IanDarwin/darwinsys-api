package com.darwinsys.locks;

import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;
import static java.nio.file.StandardWatchEventKinds.OVERFLOW;

import java.io.*;
import static java.lang.System.Logger.Level.*;

import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/// Uses a Mailbox directory which different apps can share.as long as each uses a uniq name.
public class SingleAppInstanceLock {

	public static final String MAILBOX_DIR_PATH = "/tmp/singleInstance";
	static System.Logger log = System.getLogger("SingleAppInstanceLock");
	private static RandomAccessFile randomAccessFile;
	private static volatile boolean done = false;
	private static FileLock fileLock;
	private static Path mailboxFile;

	/**
	 * Ensure there is only one instance of an app running at a time.
	 * Called both by the first and by subsequent instances.
	 * @author Original version of lockInstance method by Robert at https://stackoverflow.com/a/2002948
	 * Retrieved 2026-12-01, License - CC BY-SA 4.0
	 * @param mailboxFileName An app-specific filename to use for locking.
	 * @param consumer Code to run when a file is modified
	 */
	public static boolean lockInstance(final String mailboxFileName, final Consumer<String> consumer) {
		try {
			final Path mboxDir = Path.of(MAILBOX_DIR_PATH);
			final Path mailboxDirPath = Files.exists(mboxDir) ?
				mboxDir : 
				Files.createDirectories(mboxDir); // Obviously not createTempDirectory()!
			mailboxFile = mailboxDirPath.resolve(mailboxFileName);
			log.log(TRACE, "Mailbox file path is = " + mailboxFile);
			// RandomeAccessFile - constructor opens file if it exists, only creates first time.
			randomAccessFile = new RandomAccessFile(mailboxFile.toFile(), "rw");
			fileLock = randomAccessFile.getChannel().tryLock(Long.MAX_VALUE - 1, 1, false);
			if (fileLock != null) {    // We are the first instance.
				Runtime.getRuntime().addShutdownHook(new Thread() { // Ancient API, requires its own Thread
					public void run() {
						try {
							fileLock.release();
							randomAccessFile.close();
							Files.delete(mailboxFile);
						} catch (Exception e) {
							log.log(ERROR, "Unable to remove lock file: " + mailboxFileName, e);
						}
					}
				});
				setupWatcherService(mailboxDirPath, mailboxFile, consumer);
				return true;
			} else {
				// We are NOT the first instance
				randomAccessFile.close();
				return false;
			}
		} catch (Exception e) {
			throw new RuntimeException("Unable to create and/or lock file: " + mailboxFileName, e);
		}
	}

	public void close() {
		try {
			fileLock.release();
			randomAccessFile.close();
			Files.delete(mailboxFile);
		} catch (IOException e) {
			throw new RuntimeException("Canthappenn(?) randomeAccessFile.close failed");
		}
		done = true;
    }

	/**
	 * Set up the Watcher service. Only called from the first instance of the app.
	 * Java's WatcherService only lets you watch directories, not files, so we
	 * watch this directory, log and ignore not-our-file files.
	 * @param lockFileDir
	 * @throws IOException
	 */
	private static void setupWatcherService(Path lockFileDir, Path lockFile, Consumer<String> consumer) throws IOException {
		WatchService watcher = FileSystems.getDefault().newWatchService();
		WatchEvent.Kind<?>[] watchKinds = { ENTRY_MODIFY };
		lockFileDir.register(watcher, watchKinds);
		Runnable setupInner = () -> {
			while (!done) {
				final WatchKey key;
				try {
					key = watcher.take();	// Blocking
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					log.log(WARNING, "Mailbox watcher interrupted; no longer watching " + lockFile);
					return;
				}
				for (WatchEvent<?> e : key.pollEvents()) {
					// This runs under submit(), which discards exceptions: one uncaught
					// exception here would silently end the loop, and with it the mailbox.
					try {
						if (e.kind() == OVERFLOW) {	// Events were lost; there is no context()
							log.log(WARNING, "Mailbox watcher overflow");
							continue;
						}
						String fileName = e.context().toString();
						log.log(INFO, "Saw event " + e.kind() + " on " + fileName);
						if (fileName.equals(lockFile.getFileName().toString())) {
							log.log(TRACE, "Got a message/request!");
							// Do NOT use Files.read*() here, closing a second descriptor drops the file lock
							randomAccessFile.seek(0);
							byte[] bytes = new byte[(int) randomAccessFile.length()];
							randomAccessFile.readFully(bytes);
							String message = new String(bytes, StandardCharsets.UTF_8);
							if (message.isEmpty()) {
								// A sender that truncates then writes causes an event in between
								log.log(TRACE, "Empty mailbox (sender mid-write?), ignoring");
								continue;
							}
							consumer.accept(message);
						} else {
							log.log(INFO, String.format("Not for us! %s != %s", fileName, lockFile.getFileName()));
						}
					} catch (Exception ex) {
						log.log(ERROR, "Error handling mailbox event; still watching", ex);
					}
				}
				if (!key.reset()) {
					log.log(WARNING, "Mailbox directory no longer watchable: " + lockFileDir);
					return;
				}
			}
		};
		Executors.newSingleThreadExecutor().submit(setupInner);
	}
}
