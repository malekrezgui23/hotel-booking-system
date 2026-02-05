package com.hotel.scheduler;

import com.hotel.ejb.BookingServiceBean;
import com.hotel.entity.Booking;
import com.hotel.entity.BookingStatus;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CleanupExpiredBookingsJob implements Job {

    private static final Logger LOGGER = Logger.getLogger(CleanupExpiredBookingsJob.class.getName());

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        LOGGER.info("Starting Cleanup Expired Bookings Job...");
        
        try {
            InitialContext ctx = new InitialContext();
            BookingServiceBean bookingService = (BookingServiceBean) 
                ctx.lookup("java:global/hotel-booking/BookingServiceBean");

            List<Booking> allBookings = bookingService.findAllBookings();
            LocalDate today = LocalDate.now();
            int cleanedCount = 0;
            
            for (Booking booking : allBookings) {
                if (booking.getCheckInDate().isBefore(today) && 
                    booking.getStatus() == BookingStatus.PENDING) {
                    bookingService.markAsNoShow(booking.getId());
                    cleanedCount++;
                    LOGGER.log(Level.INFO, "Marked booking as NO_SHOW: {0}", 
                        booking.getBookingConfirmationCode());
                }
            }
            
            LOGGER.log(Level.INFO, "Cleanup completed. Marked {0} bookings as NO_SHOW", cleanedCount);
            
        } catch (NamingException e) {
            LOGGER.log(Level.SEVERE, "Failed to lookup EJB", e);
            throw new JobExecutionException(e);
        }
    }
}
