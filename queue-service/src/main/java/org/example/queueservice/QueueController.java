package org.example.queueservice;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/queues")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    @PostMapping("/checkin")
    public ResponseEntity<QueueEntryDto> checkIn(@RequestBody CheckInRequest request) {
        try {
            QueueEntryDto created = queueService.checkIn(request.getBookingId());
            return ResponseEntity
                    .created(URI.create("/queues/" + created.getId()))
                    .body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build(); // bookingId invalide
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); // deja en file
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<QueueEntryDto>> getQueue(
            @RequestParam Long serviceId,
            @RequestParam(required = false) String status
    ) {
        List<QueueEntryDto> queue = queueService.getQueueForService(serviceId, status);
        return ResponseEntity.ok(queue);
    }

    @PostMapping("/next")
    public ResponseEntity<QueueEntryDto> callNext(@RequestParam Long serviceId) {
        try {
            QueueEntryDto next = queueService.callNext(serviceId);
            return ResponseEntity.ok(next);
        } catch (IllegalStateException e) {
            return ResponseEntity.notFound().build(); // personne en attente
        }
    }
}
