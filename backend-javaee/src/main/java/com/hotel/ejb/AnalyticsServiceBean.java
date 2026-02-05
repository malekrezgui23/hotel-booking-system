package com.hotel.ejb;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Stateless
public class AnalyticsServiceBean {

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    public Map<String, Object> getOccupancyRate(LocalDate startDate, LocalDate endDate) {
        String jpql = "SELECT COUNT(DISTINCT b.room.id) FROM Booking b " +
                     "WHERE b.checkInDate <= :endDate AND b.checkOutDate >= :startDate " +
                     "AND b.status IN ('CONFIRMED', 'CHECKED_IN')";
        
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        Long occupiedRooms = query.getSingleResult();
        
        Long totalRooms = em.createQuery("SELECT COUNT(r) FROM Room r", Long.class).getSingleResult();
        
        double rate = totalRooms > 0 ? (occupiedRooms.doubleValue() / totalRooms) * 100 : 0;
        
        Map<String, Object> result = new HashMap<>();
        result.put("occupancyRate", rate);
        result.put("occupiedRooms", occupiedRooms);
        result.put("totalRooms", totalRooms);
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        
        return result;
    }

    public Map<String, Object> getRevenueStatistics() {
        String jpql = "SELECT SUM(b.totalPrice), COUNT(b), AVG(b.totalPrice) FROM Booking b " +
                     "WHERE b.status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT')";
        
        Object[] result = em.createQuery(jpql, Object[].class).getSingleResult();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", result[0] != null ? result[0] : BigDecimal.ZERO);
        stats.put("totalBookings", result[1] != null ? result[1] : 0L);
        stats.put("averageBookingValue", result[2] != null ? result[2] : BigDecimal.ZERO);
        
        return stats;
    }

    public List<Map<String, Object>> getMonthlyRevenue(int year) {
        String jpql = "SELECT MONTH(b.checkInDate), SUM(b.totalPrice) FROM Booking b " +
                     "WHERE YEAR(b.checkInDate) = :year " +
                     "AND b.status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT') " +
                     "GROUP BY MONTH(b.checkInDate) ORDER BY MONTH(b.checkInDate)";
        
        List<Object[]> results = em.createQuery(jpql, Object[].class)
                                  .setParameter("year", year)
                                  .getResultList();
        
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> data = new HashMap<>();
            data.put("month", row[0]);
            data.put("revenue", row[1]);
            monthlyData.add(data);
        }
        
        return monthlyData;
    }

    public Map<String, Long> getBookingStatusDistribution() {
        String jpql = "SELECT b.status, COUNT(b) FROM Booking b GROUP BY b.status";
        List<Object[]> results = em.createQuery(jpql, Object[].class).getResultList();
        
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] row : results) {
            distribution.put(row[0].toString(), (Long) row[1]);
        }
        
        return distribution;
    }

    public double getCancellationRate() {
        Long totalBookings = em.createQuery("SELECT COUNT(b) FROM Booking b", Long.class).getSingleResult();
        Long cancelledBookings = em.createQuery(
            "SELECT COUNT(b) FROM Booking b WHERE b.status = 'CANCELLED'", Long.class).getSingleResult();
        
        return totalBookings > 0 ? (cancelledBookings.doubleValue() / totalBookings) * 100 : 0;
    }
}
