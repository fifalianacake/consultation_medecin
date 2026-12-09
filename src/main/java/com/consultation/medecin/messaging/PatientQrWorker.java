package com.consultation.medecin.messaging;

import com.consultation.medecin.service.PatientQrGenerator;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Level;
import java.util.logging.Logger;


public class PatientQrWorker {
    private static final Logger LOGGER = Logger.getLogger(PatientQrWorker.class.getName());

    public static void main(String[] args) throws Exception {
        PatientQrGenerator generator = new PatientQrGenerator();
        Connection connection;
        try {
            connection = QrCodeQueue.connect("consultation-medecin-qr-worker");
        } catch (Exception e) {
            LOGGER.severe("Cannot connect to RabbitMQ (is it running?): " + e.getMessage());
            System.exit(1);
            return;
        }
        Channel channel = connection.createChannel();
        QrCodeQueue.declare(channel);
        channel.basicQos(1);

        DeliverCallback onMessage = (tag, delivery) -> {
            long deliveryTag = delivery.getEnvelope().getDeliveryTag();
            String body = new String(delivery.getBody(), StandardCharsets.UTF_8).trim();
            try {
                int id = Integer.parseInt(body);
                boolean created = generator.generateFor(id);
                LOGGER.info("Patient " + id + ": " + (created ? "QR code created" : "QR code already present"));
                channel.basicAck(deliveryTag, false);
            } catch (NumberFormatException e) {
                LOGGER.warning("Ignored message, not a patient id: " + body);
                channel.basicReject(deliveryTag, false);
            } catch (Exception e) {
                // dropped, not requeued, so a broken message cannot loop forever; ./generate-qr.sh catches up
                LOGGER.log(Level.SEVERE, "QR code for patient " + body + " failed", e);
                channel.basicReject(deliveryTag, false);
            }
        };
        channel.basicConsume(QrCodeQueue.NAME, false, onMessage, tag -> { });
        LOGGER.info("Waiting for patients on queue '" + QrCodeQueue.NAME + "' (Ctrl+C to stop)");

        CountDownLatch stop = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                connection.close();
            } catch (Exception ignored) {
                // exiting anyway
            }
            stop.countDown();
        }));
        stop.await();
    }
}
