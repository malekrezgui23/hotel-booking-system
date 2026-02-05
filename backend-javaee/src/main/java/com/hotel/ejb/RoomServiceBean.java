package com.hotel.ejb;

import com.hotel.entity.Room;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Stateless
public class RoomServiceBean {

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    public Room createRoom(Room room) {
        em.persist(room);
        return room;
    }

    public Room updateRoom(Long id, Room roomDetails) {
        Room room = em.find(Room.class, id);
        if (room != null) {
            room.setRoomType(roomDetails.getRoomType());
            room.setRoomPrice(roomDetails.getRoomPrice());
            room.setRoomDescription(roomDetails.getRoomDescription());
            room.setRoomPhotoUrl(roomDetails.getRoomPhotoUrl());
            room.setRoomPhoto(roomDetails.getRoomPhoto());
            room.setIsAvailable(roomDetails.getIsAvailable());
            room.setMaxGuests(roomDetails.getMaxGuests());
            room.setRoomNumber(roomDetails.getRoomNumber());
            return em.merge(room);
        }
        return null;
    }

    public void deleteRoom(Long id) {
        Room room = em.find(Room.class, id);
        if (room != null) {
            em.remove(room);
        }
    }

    public Room findById(Long id) {
        return em.find(Room.class, id);
    }

    public List<Room> findAllRooms() {
        TypedQuery<Room> query = em.createNamedQuery("Room.findAll", Room.class);
        return query.getResultList();
    }

    public List<Room> findByType(String roomType) {
        TypedQuery<Room> query = em.createNamedQuery("Room.findByType", Room.class);
        query.setParameter("roomType", roomType);
        return query.getResultList();
    }

    public List<Room> findAvailableRooms() {
        TypedQuery<Room> query = em.createNamedQuery("Room.findAvailable", Room.class);
        return query.getResultList();
    }

    public List<String> getAllRoomTypes() {
        TypedQuery<String> query = em.createQuery(
            "SELECT DISTINCT r.roomType FROM Room r ORDER BY r.roomType", 
            String.class
        );
        return query.getResultList();
    }

    public List<Room> findAvailableRoomsByDateAndType(LocalDate checkInDate, LocalDate checkOutDate, String roomType) {
        String jpql = "SELECT r FROM Room r WHERE r.roomType = :roomType " +
                     "AND r.isAvailable = true " +
                     "AND r.id NOT IN (" +
                     "  SELECT b.room.id FROM Booking b " +
                     "  WHERE b.status NOT IN ('CANCELLED', 'NO_SHOW') " +
                     "  AND ((b.checkInDate <= :checkOutDate AND b.checkOutDate >= :checkInDate))" +
                     ")";
        
        TypedQuery<Room> query = em.createQuery(jpql, Room.class);
        query.setParameter("roomType", roomType);
        query.setParameter("checkInDate", checkInDate);
        query.setParameter("checkOutDate", checkOutDate);
        
        return query.getResultList();
    }

    public boolean isRoomAvailable(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        String jpql = "SELECT COUNT(b) FROM Booking b " +
                     "WHERE b.room.id = :roomId " +
                     "AND b.status NOT IN ('CANCELLED', 'NO_SHOW') " +
                     "AND ((b.checkInDate <= :checkOutDate AND b.checkOutDate >= :checkInDate))";
        
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("roomId", roomId);
        query.setParameter("checkInDate", checkInDate);
        query.setParameter("checkOutDate", checkOutDate);
        
        return query.getSingleResult() == 0;
    }

    public void updateRoomAvailability(Long roomId, boolean isAvailable) {
        Room room = em.find(Room.class, roomId);
        if (room != null) {
            room.setIsAvailable(isAvailable);
            em.merge(room);
        }
    }

    public List<Room> searchRooms(String roomType, BigDecimal minPrice, BigDecimal maxPrice) {
        StringBuilder jpql = new StringBuilder("SELECT r FROM Room r WHERE 1=1");
        
        if (roomType != null && !roomType.isEmpty()) {
            jpql.append(" AND r.roomType = :roomType");
        }
        if (minPrice != null) {
            jpql.append(" AND r.roomPrice >= :minPrice");
        }
        if (maxPrice != null) {
            jpql.append(" AND r.roomPrice <= :maxPrice");
        }
        
        TypedQuery<Room> query = em.createQuery(jpql.toString(), Room.class);
        
        if (roomType != null && !roomType.isEmpty()) {
            query.setParameter("roomType", roomType);
        }
        if (minPrice != null) {
            query.setParameter("minPrice", minPrice);
        }
        if (maxPrice != null) {
            query.setParameter("maxPrice", maxPrice);
        }
        
        return query.getResultList();
    }
}
