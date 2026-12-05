package com.fitness.aiservice.service;


import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    @Value("${rabbitmq.queue.name}")
    private String queue;

    private final ActivityAiService activityAiService;
    private final RecommendationService recommendationService;

    @RabbitListener(queues = "activity.queue")
    public void processActivity(Activity activity) {

        log.info("Received activity for processing: {}", activity.getId());
        Recommendation recommendation = activityAiService.generateRecommendation(activity);
        if (recommendation == null) {
            log.error("Unable to generate recommendation for activity: {}", activity.getId());
            return;
        }

        recommendationService.addRecommendation(recommendation);
        log.info("Saved recommendation for activity: {}", activity.getId());
    }
}
