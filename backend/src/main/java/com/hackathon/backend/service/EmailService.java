package com.hackathon.backend.service;

import com.hackathon.backend.model.Booking;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    @Async
    public void sendBookingConfirmation(Booking booking) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(booking.getUser().getEmail());
            helper.setSubject("Booking Confirmation - " + booking.getBookingRef());

            String content = buildBookingEmailContent(booking);
            helper.setText(content, true);

            mailSender.send(message);
            logger.info("Booking confirmation email sent to {} for reservation {}", 
                booking.getUser().getEmail(), booking.getBookingRef());

        } catch (MessagingException e) {
            logger.error("Failed to send booking confirmation email: ", e);
        }
    }

    private String buildBookingEmailContent(Booking booking) {
        return "<html>" +
               "<body>" +
               "<h2>Booking Confirmation</h2>" +
               "<p>Dear " + booking.getUser().getName() + ",</p>" +
               "<p>Thank you for your booking! Your reservation has been confirmed.</p>" +
               "<h3>Reservation Details:</h3>" +
               "<ul>" +
               "<li><strong>Reservation Number:</strong> " + booking.getBookingRef() + "</li>" +
               "<li><strong>Hotel:</strong> " + booking.getRoom().getHotel().getName() + "</li>" +
               "<li><strong>Room Type:</strong> " + booking.getRoom().getRoomType() + "</li>" +
               "<li><strong>Check-in:</strong> " + booking.getCheckIn().format(dateFormatter) + "</li>" +
               "<li><strong>Check-out:</strong> " + booking.getCheckOut().format(dateFormatter) + "</li>" +
               "<li><strong>Guests:</strong> " + booking.getGuests() + "</li>" +
               "<li><strong>Total Price:</strong> $" + booking.getTotalPrice() + "</li>" +
               "</ul>" +
               "<p>We look forward to seeing you!</p>" +
               "<p>Best regards,<br/>Hotel Management Team</p>" +
               "</body>" +
               "</html>";
    }
}
