package com.hotel.ejb;

import com.hotel.entity.*;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class EmailServiceBean {

    private static final Logger LOGGER = Logger.getLogger(EmailServiceBean.class.getName());

    @Resource(name = "mail/HotelBooking")
    private Session mailSession;

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    @Asynchronous
    public void sendBookingConfirmationEmail(Booking booking) {
        String subject = "Booking Confirmation - " + booking.getBookingConfirmationCode();
        String body = buildBookingConfirmationEmailBody(booking);
        
        sendEmail(booking.getGuestEmail(), subject, body, EmailType.BOOKING_CONFIRMATION);
    }

    @Asynchronous
    public void sendBookingReminderEmail(Booking booking) {
        String subject = "Booking Reminder - Check-in Tomorrow";
        String body = buildBookingReminderEmailBody(booking);
        
        sendEmail(booking.getGuestEmail(), subject, body, EmailType.BOOKING_REMINDER);
    }

    @Asynchronous
    public void sendBookingCancellationEmail(Booking booking) {
        String subject = "Booking Cancellation - " + booking.getBookingConfirmationCode();
        String body = buildBookingCancellationEmailBody(booking);
        
        sendEmail(booking.getGuestEmail(), subject, body, EmailType.BOOKING_CANCELLATION);
    }

    @Asynchronous
    public void sendPaymentConfirmationEmail(Payment payment) {
        String subject = "Payment Confirmation - " + payment.getTransactionId();
        String body = buildPaymentConfirmationEmailBody(payment);
        
        sendEmail(payment.getBooking().getGuestEmail(), subject, body, EmailType.PAYMENT_CONFIRMATION);
    }

    @Asynchronous
    public void sendWelcomeEmail(User user) {
        String subject = "Welcome to Hotel Booking System";
        String body = buildWelcomeEmailBody(user);
        
        sendEmail(user.getEmail(), subject, body, EmailType.WELCOME);
    }

    private void sendEmail(String recipient, String subject, String body, EmailType emailType) {
        EmailLog emailLog = new EmailLog(recipient, subject, body, emailType);
        
        try {
            Message message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress("noreply@hotelbooking.com"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
            message.setSubject(subject);
            message.setContent(body, "text/html; charset=utf-8");
            
            Transport.send(message);
            
            emailLog.setStatus(EmailStatus.SENT);
            emailLog.setSentAt(LocalDateTime.now());
            
            LOGGER.log(Level.INFO, "Email sent successfully to: {0}", recipient);
            
        } catch (MessagingException e) {
            emailLog.setStatus(EmailStatus.FAILED);
            emailLog.setErrorMessage(e.getMessage());
            emailLog.setRetryCount(emailLog.getRetryCount() + 1);
            
            LOGGER.log(Level.SEVERE, "Failed to send email to: " + recipient, e);
        } finally {
            em.persist(emailLog);
        }
    }

    private String buildBookingConfirmationEmailBody(Booking booking) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
               ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
               ".header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }" +
               ".content { padding: 20px; background-color: #f9f9f9; }" +
               ".booking-details { background-color: white; padding: 15px; margin: 15px 0; border-left: 4px solid #4CAF50; }" +
               ".footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'><h1>Booking Confirmed!</h1></div>" +
               "<div class='content'>" +
               "<p>Dear " + booking.getGuestFullName() + ",</p>" +
               "<p>Thank you for your booking. Your reservation has been confirmed.</p>" +
               "<div class='booking-details'>" +
               "<h3>Booking Details:</h3>" +
               "<p><strong>Confirmation Code:</strong> " + booking.getBookingConfirmationCode() + "</p>" +
               "<p><strong>Room Type:</strong> " + booking.getRoom().getRoomType() + "</p>" +
               "<p><strong>Check-in Date:</strong> " + booking.getCheckInDate().format(formatter) + "</p>" +
               "<p><strong>Check-out Date:</strong> " + booking.getCheckOutDate().format(formatter) + "</p>" +
               "<p><strong>Number of Guests:</strong> " + booking.getTotalNumOfGuests() + "</p>" +
               "<p><strong>Total Price:</strong> $" + booking.getTotalPrice() + "</p>" +
               "</div>" +
               "<p>Please present your confirmation code at check-in.</p>" +
               "<p>We look forward to welcoming you!</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>Hotel Booking System | Contact: support@hotelbooking.com</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }

    private String buildBookingReminderEmailBody(Booking booking) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
               ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
               ".header { background-color: #2196F3; color: white; padding: 20px; text-align: center; }" +
               ".content { padding: 20px; background-color: #f9f9f9; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'><h1>Check-in Reminder</h1></div>" +
               "<div class='content'>" +
               "<p>Dear " + booking.getGuestFullName() + ",</p>" +
               "<p>This is a friendly reminder that your check-in is tomorrow!</p>" +
               "<p><strong>Confirmation Code:</strong> " + booking.getBookingConfirmationCode() + "</p>" +
               "<p><strong>Check-in Date:</strong> " + booking.getCheckInDate().format(formatter) + "</p>" +
               "<p>We look forward to seeing you soon!</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }

    private String buildBookingCancellationEmailBody(Booking booking) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
               ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
               ".header { background-color: #f44336; color: white; padding: 20px; text-align: center; }" +
               ".content { padding: 20px; background-color: #f9f9f9; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'><h1>Booking Cancelled</h1></div>" +
               "<div class='content'>" +
               "<p>Dear " + booking.getGuestFullName() + ",</p>" +
               "<p>Your booking has been cancelled as requested.</p>" +
               "<p><strong>Confirmation Code:</strong> " + booking.getBookingConfirmationCode() + "</p>" +
               "<p>If you have any questions, please contact our support team.</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }

    private String buildPaymentConfirmationEmailBody(Payment payment) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
               ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
               ".header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }" +
               ".content { padding: 20px; background-color: #f9f9f9; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'><h1>Payment Confirmed</h1></div>" +
               "<div class='content'>" +
               "<p>Your payment has been processed successfully.</p>" +
               "<p><strong>Transaction ID:</strong> " + payment.getTransactionId() + "</p>" +
               "<p><strong>Amount:</strong> $" + payment.getAmount() + "</p>" +
               "<p><strong>Payment Method:</strong> " + payment.getPaymentMethod() + "</p>" +
               "<p>Thank you for your payment!</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }

    private String buildWelcomeEmailBody(User user) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
               ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
               ".header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }" +
               ".content { padding: 20px; background-color: #f9f9f9; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'><h1>Welcome to Hotel Booking!</h1></div>" +
               "<div class='content'>" +
               "<p>Dear " + user.getFirstName() + " " + user.getLastName() + ",</p>" +
               "<p>Welcome to our Hotel Booking System! We're excited to have you with us.</p>" +
               "<p>You can now browse available rooms and make reservations.</p>" +
               "<p>If you have any questions, feel free to contact our support team.</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
}
