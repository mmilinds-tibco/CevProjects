package com.ceva.eai.bwce.generic.cfw.scheduler.cron;

import java.util.Date;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Scheduled thread-pool executor implementation that leverages a Quartz
 * CronExpression to calculate future execution times for scheduled tasks.
 */
public class CronThreadPoolExecutor extends ScheduledThreadPoolExecutor implements CronExecutorService {

	/**
	 * Constructs a new CronThreadPoolExecutor.
	 *
	 * @param corePoolSize
	 */
	public CronThreadPoolExecutor(int corePoolSize) {
		super(corePoolSize);
	}

	/**
	 * Constructs a new CronThreadPoolExecutor.
	 *
	 * @param corePoolSize
	 */
	public CronThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory) {
		super(corePoolSize, threadFactory);
	}

	/**
	 * Constructs a new CronThreadPoolExecutor.
	 *
	 * @param corePoolSize
	 */
	public CronThreadPoolExecutor(int corePoolSize, RejectedExecutionHandler handler) {
		super(corePoolSize, handler);
	}

	/**
	 * Constructs a new CronThreadPoolExecutor.
	 *
	 * @param corePoolSize
	 * @param handler
	 */
	public CronThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
		super(corePoolSize, threadFactory, handler);
	}

	private boolean canContinue() {
		return !this.isShutdown() && !this.isTerminated() && !this.isTerminating();
	}

	/**
	 * {@inheritDoc}
	 *
	 */
	@Override
	public void schedule(final Runnable task, final CronExpression expression) {
		if (task == null) {
			throw new NullPointerException();
		}
		this.setCorePoolSize(this.getCorePoolSize() + 1);
		Runnable scheduleTask = new Runnable() {
			private boolean canContinue() {
				return !CronThreadPoolExecutor.this.isShutdown() && !CronThreadPoolExecutor.this.isTerminated() && !CronThreadPoolExecutor.this.isTerminating();
			}

			/**
			 * @see java.lang.Runnable#run()
			 */
			@Override
			public void run() {
				Date now = new Date();
				// System.out.println("Start");
				Date time = expression.getNextValidTimeAfter(expression.getNextInvalidTimeAfter(now));// expression.getNextValidTimeAfter(now);
				// System.out.println(" nextValid:" + expression.getNextValidTimeAfter(now) + "
				// nextInvalid:" + expression.getNextInvalidTimeAfter(now));

				try {
					while (time != null) {
						// System.out.println(now.toString() + " next: " + time.toString());
						if (now.before(time)) {
							ScheduledFuture<?> future = CronThreadPoolExecutor.this.schedule(task, time.getTime() - now.getTime(), TimeUnit.MILLISECONDS);
							while (!future.isDone() && !future.isCancelled() && canContinue()) {
								try {
									future.get(500, TimeUnit.MILLISECONDS);
								} catch (TimeoutException toe) {
									if (!canContinue()) {
										future.cancel(true);
									}
								}
							}
						}
						now = new Date();
						// System.out.println(" nextValid:" + expression.getNextValidTimeAfter(now) +
						// "nextInvalid:" + expression.getNextInvalidTimeAfter(now));
						// while (now.before(time)) {
						// TimeUnit.MILLISECONDS.sleep(time.getTime() - now.getTime());
						// now = new Date();
						// }
						if (canContinue()) {
							time = expression.getNextValidTimeAfter(expression.getNextInvalidTimeAfter(now));
							if (time.getTime() - now.getTime() <= 0) {
								time = expression.getNextValidTimeAfter(now);
							}
							// System.out.println("next in " + (time.getTime() - now.getTime()) + "
							// milliseconds");
						} else {
							// System.out.println("Cannot continue");
							CronThreadPoolExecutor.this.remove(task);
							CronThreadPoolExecutor.this.purge();
							Thread.currentThread().interrupt();
							time = null;
						}
					}
					// System.out.println("---Ended inner ");
				} catch (ExecutionException e) {
					// error during execution
				} catch (RejectedExecutionException e) {
					// Occurs if executor was already shutdown when schedule() is called
				} catch (CancellationException e) {
					// Occurs when scheduled, but not yet executed tasks are canceled during
					// shutdown
				} catch (InterruptedException e) {
					// Occurs when executing tasks are interrupted during shutdownNow()
					Thread.currentThread().interrupt();
				}
				// System.out.println("---Ended outer");

			}
		};
		if (canContinue()) {
			// System.out.println("*** Execute");
			this.execute(scheduleTask);
		}
	}
}