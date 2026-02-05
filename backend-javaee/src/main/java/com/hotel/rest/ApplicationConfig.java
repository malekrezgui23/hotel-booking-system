package com.hotel.rest;

import org.glassfish.jersey.media.multipart.MultiPartFeature;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

@ApplicationPath("/api")
public class ApplicationConfig extends Application {
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        
        // Register MultiPartFeature for file uploads
        classes.add(MultiPartFeature.class);
        
        // Register all resource classes
        classes.add(AuthResource.class);
        classes.add(UserResource.class);
        classes.add(RoomResource.class);
        classes.add(BookingResource.class);
        classes.add(PaymentResource.class);
        classes.add(AnalyticsResource.class);
        
        // Register filters
        classes.add(com.hotel.security.CORSFilter.class);
        classes.add(com.hotel.security.JWTFilter.class);
        classes.add(com.hotel.security.RoleFilter.class);
        
        return classes;
    }
}
