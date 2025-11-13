package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationTaskService {

    private final Logger logger = LoggerFactory.getLogger(NotificationTaskService.class);
    private final NotificationTaskRepository notificationTaskRepository;
    private final TelegramBot telegramBot;

    public NotificationTaskService(NotificationTaskRepository notificationTaskRepository,
                                   TelegramBot telegramBot) {
        this.notificationTaskRepository = notificationTaskRepository;
        this.telegramBot = telegramBot;
    }

    @Scheduled(cron = "0 0/1 * * * *") // каждый 1 минуту
    public void sendNotifications() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        logger.info("Проверка задач на текущую минуту: {}", now);

        List<NotificationTask> tasks = notificationTaskRepository.findAllBySendTime(now);

        System.out.println("Найдено задач на текущую минуту: " + tasks.size());
        logger.info("Проверка задач на текущую минуту: {}", now);
        logger.info("Найдено задач: {}", tasks.size());

        for (NotificationTask task : tasks) {
            telegramBot.execute(new SendMessage(task.getChatId(), task.getMessageText()));
            task.setSent(true);
            notificationTaskRepository.save(task);
            logger.info("Отправлено уведомление: {}", task.getMessageText());
        }
    }
}
