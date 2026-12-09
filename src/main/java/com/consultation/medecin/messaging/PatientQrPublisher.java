package com.consultation.medecin.messaging;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.MessageProperties;

import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;


public final class PatientQrPublisher {
    private static final Logger LOGGER = Logger.getLogger(PatientQrPublisher.class.getName());
    private static final PatientQrPublisher INSTANCE = new PatientQrPublisher();

    private Connection connection;
    private Channel channel;

    private PatientQrPublisher() {
    }

    public static PatientQrPublisher get() {
        return INSTANCE;
    }

    /** @return true if the message was handed to RabbitMQ */
    public synchronized boolean publish(int patientId) {
        try {
            if (channel == null || !channel.isOpen()) {
                open();
            }
            channel.basicPublish("", QrCodeQueue.NAME, MessageProperties.PERSISTENT_TEXT_PLAIN,
                    String.valueOf(patientId).getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "QR code request for patient " + patientId
                    + " not sent to RabbitMQ (run ./generate-qr.sh later): " + e.getMessage());
            close();
            return false;
        }
    }

    private void open() throws Exception {
        close();
        connection = QrCodeQueue.connect("consultation-medecin-web");
        channel = connection.createChannel();
        QrCodeQueue.declare(channel);
    }

    private void close() {
        try {
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
        } catch (Exception ignored) {
            // already broken
        }
        connection = null;
        channel = null;
    }
}
