package com.hotel.scheduler;

import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Startup
public class QuartzSchedulerConfig {

    private static final Logger LOGGER = Logger.getLogger(QuartzSchedulerConfig.class.getName());
    private Scheduler scheduler;

    @PostConstruct
    public void init() {
        try {
            scheduler = StdSchedulerFactory.getDefaultScheduler();
            
            // Schedule Booking Reminder Job (runs daily at 9 AM)
            JobDetail reminderJob = JobBuilder.newJob(BookingReminderJob.class)
                .withIdentity("bookingReminderJob", "bookingGroup")
                .build();
            
            Trigger reminderTrigger = TriggerBuilder.newTrigger()
                .withIdentity("bookingReminderTrigger", "bookingGroup")
                .withSchedule(CronScheduleBuilder.dailyAtHourAndMinute(9, 0))
                .build();
            
            scheduler.scheduleJob(reminderJob, reminderTrigger);
            
            // Schedule Cleanup Job (runs daily at midnight)
            JobDetail cleanupJob = JobBuilder.newJob(CleanupExpiredBookingsJob.class)
                .withIdentity("cleanupJob", "maintenanceGroup")
                .build();
            
            Trigger cleanupTrigger = TriggerBuilder.newTrigger()
                .withIdentity("cleanupTrigger", "maintenanceGroup")
                .withSchedule(CronScheduleBuilder.dailyAtHourAndMinute(0, 0))
                .build();
            
            scheduler.scheduleJob(cleanupJob, cleanupTrigger);
            
            // Start the scheduler
            scheduler.start();
            
            LOGGER.info("Quartz Scheduler started successfully");
            
        } catch (SchedulerException e) {
            LOGGER.log(Level.SEVERE, "Failed to start Quartz Scheduler", e);
        }
    }

    @PreDestroy
    public void shutdown() {
        try {
            if (scheduler != null && !scheduler.isShutdown()) {
                scheduler.shutdown(true);
                LOGGER.info("Quartz Scheduler shut down successfully");
            }
        } catch (SchedulerException e) {
            LOGGER.log(Level.SEVERE, "Failed to shutdown Quartz Scheduler", e);
        }
    }
}
