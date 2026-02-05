package com.hotel.ejb;

import com.hotel.dto.BookingRequest;
import com.hotel.dto.BookingResponse;
import com.hotel.entity.Booking;
import com.hotel.entity.BookingStatus;
import com.hotel.entity.Room;
import com.hotel.entity.User;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Stateless
public class BookingServiceBean {

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    @EJB
    private RoomServiceBean roomService;

    @EJB
    private EmailServiceBean emailService;

    @EJB
    private QRCodeServiceBean qrCodeService;

    public Booking createBookingFromRequest(BookingRequest request) {
        // Validate room exists and is available
        Room room = em.find(Room.class, request.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("Room not found");
        }

        // Validate user exists
        User user = em.find(User.class, request.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Check room availability
        if (!isRoomAvailableForBooking(request.getRoomId(), request.getCheckInDate(), request.getCheckOutDate())) {
            throw new IllegalArgumentException("Room is not available for the selected dates");
        }

        // Create booking entity
        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setUser(user);
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setGuestFullName(request.getGuestFullName());
        booking.setGuestEmail(request.getGuestEmail());
        booking.setNumOfAdults(request.getNumOfAdults());
        booking.setNumOfChildren(request.getNumOfChildren());
        booking.setStatus(BookingStatus.PENDING);

        // Generate unique confirmation code
        String confirmationCode = generateConfirmationCode();
        booking.setBookingConfirmationCode(confirmationCode);
        
        // Calculate total price
        long numberOfDays = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        BigDecimal totalPrice = room.getRoomPrice().multiply(BigDecimal.valueOf(numberOfDays));
        booking.setTotalPrice(totalPrice);
        
        // Generate QR Code
        String qrCodeData = generateQRCodeData(booking);
        String qrCodePath = qrCodeService.generateQRCode(qrCodeData, confirmationCode);
        booking.setQrCode(qrCodePath);
        
        em.persist(booking);
        
        // Send confirmation email
        emailService.sendBookingConfirmationEmail(booking);
        
        return booking;
    }

    public Booking createBooking(Booking booking) {
        // Generate unique confirmation code
        String confirmationCode = generateConfirmationCode();
        booking.setBookingConfirmationCode(confirmationCode);
        
        // Calculate total price
        long numberOfDays = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        BigDecimal totalPrice = booking.getRoom().getRoomPrice().multiply(BigDecimal.valueOf(numberOfDays));
        booking.setTotalPrice(totalPrice);
        
        // Set guest info from user
        booking.setGuestFullName(booking.getUser().getFirstName() + " " + booking.getUser().getLastName());
        booking.setGuestEmail(booking.getUser().getEmail());
        
        // Generate QR Code
        String qrCodeData = generateQRCodeData(booking);
        String qrCodePath = qrCodeService.generateQRCode(qrCodeData, confirmationCode);
        booking.setQrCode(qrCodePath);
        
        em.persist(booking);
        
        // Send confirmation email
        emailService.sendBookingConfirmationEmail(booking);
        
        return booking;
    }

    public Booking updateBooking(Long id, Booking bookingDetails) {
        Booking booking = em.find(Booking.class, id);
        if (booking != null) {
            booking.setCheckInDate(bookingDetails.getCheckInDate());
            booking.setCheckOutDate(bookingDetails.getCheckOutDate());
            booking.setNumOfAdults(bookingDetails.getNumOfAdults());
            booking.setNumOfChildren(bookingDetails.getNumOfChildren());
            booking.setStatus(bookingDetails.getStatus());
            
            // Recalculate total price
            long numberOfDays = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
            BigDecimal totalPrice = booking.getRoom().getRoomPrice().multiply(BigDecimal.valueOf(numberOfDays));
            booking.setTotalPrice(totalPrice);
            
            return em.merge(booking);
        }
        return null;
    }

    public void cancelBooking(Long id) {
        Booking booking = em.find(Booking.class, id);
        if (booking != null) {
            booking.setStatus(BookingStatus.CANCELLED);
            em.merge(booking);
            
            // Send cancellation email
            emailService.sendBookingCancellationEmail(booking);
        }
    }

    public void confirmBooking(Long id) {
        Booking booking = em.find(Booking.class, id);
        if (booking != null) {
            booking.setStatus(BookingStatus.CONFIRMED);
            em.merge(booking);
        }
    }

    public void deleteBooking(Long id) {
        Booking booking = em.find(Booking.class, id);
        if (booking != null) {
            em.remove(booking);
        }
    }

    public Booking findById(Long id) {
        return em.find(Booking.class, id);
    }

    public Optional<BookingResponse> findByConfirmationCode(String confirmationCode) {
        try {
            TypedQuery<Booking> query = em.createNamedQuery("Booking.findByConfirmationCode", Booking.class);
            query.setParameter("code", confirmationCode);
            Booking booking = query.getSingleResult();
            
            // Map to DTO within transaction to avoid LazyInitializationException
            BookingResponse response = new BookingResponse();
            response.setId(booking.getId());
            response.setCheckInDate(booking.getCheckInDate());
            response.setCheckOutDate(booking.getCheckOutDate());
            response.setGuestFullName(booking.getGuestFullName());
            response.setGuestEmail(booking.getGuestEmail());
            response.setNumOfAdults(booking.getNumOfAdults());
            response.setNumOfChildren(booking.getNumOfChildren());
            response.setBookingConfirmationCode(booking.getBookingConfirmationCode());
            response.setTotalPrice(booking.getTotalPrice());
            response.setStatus(booking.getStatus());
            response.setQrCode(booking.getQrCode());
            
            // Room info - accessed within transaction
            response.setRoomId(booking.getRoom().getId());
            response.setRoomType(booking.getRoom().getRoomType());
            response.setRoomPrice(booking.getRoom().getRoomPrice());
            
            // User info - accessed within transaction
            response.setUserId(booking.getUser().getId());
            response.setUsername(booking.getUser().getUsername());
            
            return Optional.of(response);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public List<Booking> findAllBookings() {
        TypedQuery<Booking> query = em.createNamedQuery("Booking.findAll", Booking.class);
        return query.getResultList();
    }

    public List<BookingResponse> findAllBookingsAsResponse() {
        TypedQuery<Booking> query = em.createNamedQuery("Booking.findAll", Booking.class);
        List<Booking> bookings = query.getResultList();
        
        // Map to DTOs within transaction to avoid LazyInitializationException
        return bookings.stream().map(booking -> {
            BookingResponse response = new BookingResponse();
            response.setId(booking.getId());
            response.setCheckInDate(booking.getCheckInDate());
            response.setCheckOutDate(booking.getCheckOutDate());
            response.setGuestFullName(booking.getGuestFullName());
            response.setGuestEmail(booking.getGuestEmail());
            response.setNumOfAdults(booking.getNumOfAdults());
            response.setNumOfChildren(booking.getNumOfChildren());
            response.setBookingConfirmationCode(booking.getBookingConfirmationCode());
            response.setTotalPrice(booking.getTotalPrice());
            response.setStatus(booking.getStatus());
            response.setQrCode(booking.getQrCode());
            
            // Room info - accessed within transaction
            response.setRoomId(booking.getRoom().getId());
            response.setRoomType(booking.getRoom().getRoomType());
            response.setRoomPrice(booking.getRoom().getRoomPrice());
            
            // User info - accessed within transaction
            response.setUserId(booking.getUser().getId());
            response.setUsername(booking.getUser().getUsername());
            
            return response;
        }).collect(java.util.stream.Collectors.toList());
    }

    public List<BookingResponse> findBookingsByUser(Long userId) {
        TypedQuery<Booking> query = em.createNamedQuery("Booking.findByUser", Booking.class);
        query.setParameter("userId", userId);
        List<Booking> bookings = query.getResultList();
        
        // Map to DTOs within transaction
        return bookings.stream().map(booking -> {
            BookingResponse response = new BookingResponse();
            response.setId(booking.getId());
            response.setCheckInDate(booking.getCheckInDate());
            response.setCheckOutDate(booking.getCheckOutDate());
            response.setGuestFullName(booking.getGuestFullName());
            response.setGuestEmail(booking.getGuestEmail());
            response.setNumOfAdults(booking.getNumOfAdults());
            response.setNumOfChildren(booking.getNumOfChildren());
            response.setBookingConfirmationCode(booking.getBookingConfirmationCode());
            response.setTotalPrice(booking.getTotalPrice());
            response.setStatus(booking.getStatus());
            response.setQrCode(booking.getQrCode());
            
            // Room info
            response.setRoomId(booking.getRoom().getId());
            response.setRoomType(booking.getRoom().getRoomType());
            response.setRoomPrice(booking.getRoom().getRoomPrice());
            
            // User info
            response.setUserId(booking.getUser().getId());
            response.setUsername(booking.getUser().getUsername());
            
            return response;
        }).collect(java.util.stream.Collectors.toList());
    }

    public List<Booking> findBookingsByStatus(BookingStatus status) {
        TypedQuery<Booking> query = em.createNamedQuery("Booking.findByStatus", Booking.class);
        query.setParameter("status", status);
        return query.getResultList();
    }

    public List<Booking> findUpcomingBookings() {
        String jpql = "SELECT b FROM Booking b WHERE b.checkInDate >= :today " +
                     "AND b.status IN ('PENDING', 'CONFIRMED') ORDER BY b.checkInDate";
        TypedQuery<Booking> query = em.createQuery(jpql, Booking.class);
        query.setParameter("today", LocalDate.now());
        return query.getResultList();
    }

    public List<Booking> findBookingsForReminder() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        String jpql = "SELECT b FROM Booking b WHERE b.checkInDate = :tomorrow " +
                     "AND b.status = 'CONFIRMED'";
        TypedQuery<Booking> query = em.createQuery(jpql, Booking.class);
        query.setParameter("tomorrow", tomorrow);
        return query.getResultList();
    }

    public void checkInBooking(Long id) {
        Booking booking = em.find(Booking.class, id);
        if (booking != null) {
            booking.setStatus(BookingStatus.CHECKED_IN);
            em.merge(booking);
        }
    }

    public void checkOutBooking(Long id) {
        Booking booking = em.find(Booking.class, id);
        if (booking != null) {
            booking.setStatus(BookingStatus.CHECKED_OUT);
            em.merge(booking);
        }
    }

    public void markAsNoShow(Long id) {
        Booking booking = em.find(Booking.class, id);
        if (booking != null) {
            booking.setStatus(BookingStatus.NO_SHOW);
            em.merge(booking);
        }
    }

    public boolean isRoomAvailableForBooking(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        return roomService.isRoomAvailable(roomId, checkInDate, checkOutDate);
    }

    public Long countBookingsByStatus(BookingStatus status) {
        String jpql = "SELECT COUNT(b) FROM Booking b WHERE b.status = :status";
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("status", status);
        return query.getSingleResult();
    }

    public BigDecimal getTotalRevenue() {
        String jpql = "SELECT SUM(b.totalPrice) FROM Booking b WHERE b.status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT')";
        TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
        BigDecimal result = query.getSingleResult();
        return result != null ? result : BigDecimal.ZERO;
    }

    public BigDecimal getRevenueByDateRange(LocalDate startDate, LocalDate endDate) {
        String jpql = "SELECT SUM(b.totalPrice) FROM Booking b " +
                     "WHERE b.status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT') " +
                     "AND b.checkInDate >= :startDate AND b.checkInDate <= :endDate";
        TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        BigDecimal result = query.getSingleResult();
        return result != null ? result : BigDecimal.ZERO;
    }

    private String generateConfirmationCode() {
        return "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateQRCodeData(Booking booking) {
        return String.format("Booking: %s\nGuest: %s\nRoom: %s\nCheck-in: %s\nCheck-out: %s",
            booking.getBookingConfirmationCode(),
            booking.getGuestFullName(),
            booking.getRoom().getRoomType(),
            booking.getCheckInDate(),
            booking.getCheckOutDate()
        );
    }
}
