package com.example.project_back.service.impl;

import com.example.project_back.entity.Notification;
import com.example.project_back.repository.NotificationRepository;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
  private final NotificationRepository repo;
  private final Clock clock;

  @Transactional
  public void notify(Long uid, String title, String text, String type, Long ref) {
    var n = new Notification();
    n.setUserId(uid);
    n.setTitle(title);
    n.setContent(text);
    n.setType(type);
    n.setReferenceId(ref);
    n.setCreatedAt(LocalDateTime.now(clock));
    repo.save(n);
  }
}
