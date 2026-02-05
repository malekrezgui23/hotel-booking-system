#!/bin/bash

# Start Payara
asadmin start-domain

# Wait for Payara to be ready
sleep 15

# Create JDBC Connection Pool (localhost doesn't require auth)
asadmin --host localhost --port 4848 create-jdbc-connection-pool \
    --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource \
    --restype javax.sql.DataSource \
    --property user=${DB_USER}:password=${DB_PASSWORD}:serverName=${DB_HOST}:port=${DB_PORT}:databaseName=${DB_NAME}:useSSL=false:allowPublicKeyRetrieval=true \
    HotelBookingPool

# Create JDBC Resource
asadmin --host localhost --port 4848 create-jdbc-resource \
    --connectionpoolid HotelBookingPool \
    jdbc/HotelBookingDS

# Ping to test connection
asadmin --host localhost --port 4848 ping-connection-pool HotelBookingPool

# Keep container running
tail -f /opt/payara/appserver/glassfish/domains/domain1/logs/server.log
