package pro.sky.telegrambot.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_task")
public class NotificationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(name = "message_text", nullable = false, length = 500)
    private String messageText;

    @Column(name = "send_time", nullable = false)
    private LocalDateTime sendTime;

    @Column(name = "sent", nullable = false)
    private boolean sent = false;

    public NotificationTask() {
    }

    public NotificationTask(Long chatId, String messageText, LocalDateTime sendTime) {
        this.chatId = chatId;
        this.messageText = messageText;
        this.sendTime = sendTime;
    }

    // геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }

    public void setSendTime(LocalDateTime sendTime) {
        this.sendTime = sendTime;
    }

    public boolean isSent() {
        return sent;
    }

    public void setSent(boolean sent) {
        this.sent = sent;
    }
}
