FROM payara/server-full:5.2022.5-jdk11

# Copy WAR file to autodeploy directory
COPY target/hotel-booking.war /opt/payara/appserver/glassfish/domains/domain1/autodeploy/

# Copy post-boot commands
COPY post-boot-commands.asadmin /opt/payara/appserver/glassfish/domains/domain1/config/post-boot-commands.asadmin

# Expose ports
EXPOSE 8080 4848

# Start Payara Server
CMD ["asadmin", "start-domain", "--verbose", "--postbootcommandfile", "/opt/payara/appserver/glassfish/domains/domain1/config/post-boot-commands.asadmin"]
