package com.hotel.rest;

import com.hotel.ejb.PaymentServiceBean;
import com.hotel.entity.Payment;
import com.hotel.entity.PaymentStatus;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentResource {

    @EJB
    private PaymentServiceBean paymentService;

    @GET
    public Response getAllPayments() {
        List<Payment> payments = paymentService.findAllPayments();
        return Response.ok(payments).build();
    }

    @GET
    @Path("/{id}")
    public Response getPaymentById(@PathParam("id") Long id) {
        Payment payment = paymentService.findById(id);
        if (payment != null) {
            return Response.ok(payment).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @POST
    public Response processPayment(Payment payment) {
        Payment processed = paymentService.processPayment(payment);
        return Response.status(Response.Status.CREATED).entity(processed).build();
    }

    @PUT
    @Path("/{id}/refund")
    public Response refundPayment(@PathParam("id") Long id) {
        paymentService.refundPayment(id);
        return Response.ok().build();
    }

    @GET
    @Path("/stats/total")
    public Response getTotalPayments() {
        return Response.ok(paymentService.getTotalPaymentsAmount()).build();
    }

    @POST
    @Path("/validate-card")
    @Consumes(MediaType.TEXT_PLAIN)
    public Response validateCard(String cardNumber) {
        boolean isValid = paymentService.validateCardNumber(cardNumber);
        return Response.ok(isValid).build();
    }
}
