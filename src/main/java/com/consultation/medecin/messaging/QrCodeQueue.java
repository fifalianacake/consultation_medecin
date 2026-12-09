package com.consultation.medecin.messaging;

import com.consultation.medecin.config.AppConfig;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;


public final class QrCodeQueue {
    public static final String NAME = AppConfig.get("app.rabbitmq.queue", "patient.qrcode");

    private QrCodeQueue() {
    }

    public static Connection connect(String clientName) throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(AppConfig.get("app.rabbitmq.host", "RABBITMQ_HOST", "localhost"));
        factory.setPort(Integer.parseInt(AppConfig.get("app.rabbitmq.port", "5672")));
        factory.setUsername(AppConfig.get("app.rabbitmq.username", "guest"));
        factory.setPassword(AppConfig.get("app.rabbitmq.password", "RABBITMQ_PASSWORD", "guest"));
        factory.setConnectionTimeout(5000);
        return factory.newConnection(clientName);
    }

    public static void declare(Channel channel) throws IOException {
        channel.queueDeclare(NAME, true, false, false, null);
    }
}
