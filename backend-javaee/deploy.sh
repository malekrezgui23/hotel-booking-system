#!/bin/bash

# Start Payara in background
asadmin start-domain

# Wait for Payara to be ready
sleep 15

# Deploy the WAR file (no authentication needed for local deployment)
asadmin deploy --force=true --contextroot=/hotel-booking /opt/payara/deployments/hotel-booking.war

# Keep the container running by tailing the log
tail -f /opt/payara/appserver/glassfish/domains/domain1/logs/server.log
