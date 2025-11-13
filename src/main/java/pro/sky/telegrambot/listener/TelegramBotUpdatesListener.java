package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {
    private final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    private final TelegramBot telegramBot;
    private final NotificationTaskRepository notificationTaskRepository;

    @Autowired
    public TelegramBotUpdatesListener(TelegramBot telegramBot,
                                      NotificationTaskRepository notificationTaskRepository) {
        this.telegramBot = telegramBot;
        this.notificationTaskRepository = notificationTaskRepository;
    }

    // этот метод вызывается после создания бина
    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }


    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            if (update.message() != null && update.message().text() != null) {
                String messageText = update.message().text();
                Long chatId = update.message().chat().id();
                logger.info("Получено сообщение: {}", messageText);

                if (messageText.equals("/start")) {
                    sendMessage(chatId, "Привет! Отправь сообщение в формате:\n" +
                            "дд.мм.гггг чч:мм Текст напоминания\n" +
                            "Например: 01.01.2022 20:00 Сделать домашнюю работу");
                } else {
                    Pattern pattern = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");
                    Matcher matcher = pattern.matcher(messageText);

                    if (matcher.matches()) {
                        try {
                            String dateTimeString = matcher.group(1);
                            String taskText = matcher.group(3);

                            LocalDateTime dateTime = LocalDateTime.parse(
                                    dateTimeString,
                                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                            );

                            NotificationTask task = new NotificationTask(chatId, taskText, dateTime);
                            notificationTaskRepository.save(task);

                            sendMessage(chatId, "Напоминание сохранено!");
                            logger.info("Сохранено напоминание: {}", taskText);
                        } catch (Exception e) {
                            logger.error("Ошибка при обработке сообщения: {}", messageText, e);
                            sendMessage(chatId, "Ошибка при разборе даты или текста. Попробуй ещё раз.");
                        }
                    } else {
                        sendMessage(chatId, "Неверный формат сообщения! Используй:\n" +
                                "дд.мм.гггг чч:мм Текст напоминания\n" +
                                "Например: 01.01.2022 20:00 Сделать домашнюю работу");
                    }
                }
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private void sendMessage(Long chatId, String text) {
        telegramBot.execute(new com.pengrad.telegrambot.request.SendMessage(chatId, text));
    }
}
