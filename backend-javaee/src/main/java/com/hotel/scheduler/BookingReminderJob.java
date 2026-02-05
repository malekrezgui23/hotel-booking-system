package com.hotel.scheduler;

import com.hotel.ejb.BookingServiceBean;
import com.hotel.ejb.EmailServiceBean;
import com.hotel.entity.Booking;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BookingReminderJob implements Job {

    private static final Logger LOGGER = Logger.getLogger(BookingReminderJob.class.getName());

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        LOGGER.info("Starting Booking Reminder Job...");
        
        try {
            InitialContext ctx = new InitialContext();
            BookingServiceBean bookingService = (BookingServiceBean) 
                ctx.lookup("java:global/hotel-booking/BookingServiceBean");
            EmailServiceBean emailService = (EmailServiceBean) 
                ctx.lookup("java:global/hotel-booking/EmailServiceBean");

            List<Booking> bookings = bookingService.findBookingsForReminder();
            
            LOGGER.log(Level.INFO, "Found {0} bookings for reminder", bookings.size());
            
            for (Booking booking : bookings) {
                emailService.sendBookingReminderEmail(booking);
                LOGGER.log(Level.INFO, "Sent reminder for booking: {0}", 
                    booking.getBookingConfirmationCode());
            }
            
            LOGGER.info("Booking Reminder Job completed successfully");
            
        } catch (NamingException e) {
            LOGGER.log(Level.SEVERE, "Failed to lookup EJB", e);
            throw new JobExecutionException(e);
        }
    }
}
