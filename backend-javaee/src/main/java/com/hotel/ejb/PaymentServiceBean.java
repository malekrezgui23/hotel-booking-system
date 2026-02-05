package com.hotel.ejb;

import com.hotel.entity.Payment;
import com.hotel.entity.PaymentMethod;
import com.hotel.entity.PaymentStatus;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Stateless
public class PaymentServiceBean {

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    @EJB
    private EmailServiceBean emailService;

    public Payment processPayment(Payment payment) {
        // Generate transaction ID
        String transactionId = generateTransactionId();
        payment.setTransactionId(transactionId);
        
        // Simulate payment processing
        boolean paymentSuccess = simulatePaymentProcessing(payment);
        
        if (paymentSuccess) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setPaymentDate(LocalDateTime.now());
            
            // Send payment confirmation email
            emailService.sendPaymentConfirmationEmail(payment);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Payment declined by bank");
        }
        
        em.persist(payment);
        return payment;
    }

    public Payment updatePayment(Long id, Payment paymentDetails) {
        Payment payment = em.find(Payment.class, id);
        if (payment != null) {
            payment.setStatus(paymentDetails.getStatus());
            payment.setFailureReason(paymentDetails.getFailureReason());
            return em.merge(payment);
        }
        return null;
    }

    public void refundPayment(Long id) {
        Payment payment = em.find(Payment.class, id);
        if (payment != null && payment.getStatus() == PaymentStatus.COMPLETED) {
            payment.setStatus(PaymentStatus.REFUNDED);
            em.merge(payment);
        }
    }

    public Payment findById(Long id) {
        return em.find(Payment.class, id);
    }

    public Optional<Payment> findByTransactionId(String transactionId) {
        try {
            TypedQuery<Payment> query = em.createNamedQuery("Payment.findByTransactionId", Payment.class);
            query.setParameter("transactionId", transactionId);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public List<Payment> findAllPayments() {
        TypedQuery<Payment> query = em.createNamedQuery("Payment.findAll", Payment.class);
        return query.getResultList();
    }

    public List<Payment> findPaymentsByStatus(PaymentStatus status) {
        TypedQuery<Payment> query = em.createNamedQuery("Payment.findByStatus", Payment.class);
        query.setParameter("status", status);
        return query.getResultList();
    }

    public boolean validateCardNumber(String cardNumber) {
        // Luhn Algorithm for card validation
        if (cardNumber == null || cardNumber.isEmpty()) {
            return false;
        }
        
        cardNumber = cardNumber.replaceAll("\\s+", "");
        
        if (!cardNumber.matches("\\d+")) {
            return false;
        }
        
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Integer.parseInt(cardNumber.substring(i, i + 1));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = (digit % 10) + 1;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return (sum % 10 == 0);
    }

    public String getCardBrand(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return "UNKNOWN";
        }
        
        cardNumber = cardNumber.replaceAll("\\s+", "");
        
        if (cardNumber.startsWith("4")) {
            return "VISA";
        } else if (cardNumber.startsWith("5")) {
            return "MASTERCARD";
        } else if (cardNumber.startsWith("3")) {
            return "AMEX";
        } else if (cardNumber.startsWith("6")) {
            return "DISCOVER";
        }
        
        return "UNKNOWN";
    }

    public BigDecimal getTotalPaymentsAmount() {
        String jpql = "SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED'";
        TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
        BigDecimal result = query.getSingleResult();
        return result != null ? result : BigDecimal.ZERO;
    }

    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().toUpperCase();
    }

    private boolean simulatePaymentProcessing(Payment payment) {
        // Simulate payment gateway processing
        // In real implementation, this would call actual payment gateway API
        
        // Validate card number
        if (payment.getCardLastFour() != null && payment.getCardLastFour().length() == 4) {
            // Simulate 95% success rate
            return Math.random() < 0.95;
        }
        
        return false;
    }
}
