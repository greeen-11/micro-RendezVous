package org.example.servicedirectoryservice;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceRepository repository;

    @GetMapping
    public List<ServiceDto> getAll() {
        return repository.findAll()
                .stream()
                .map(ServiceMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceDto> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ServiceMapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ServiceDto> create(@RequestBody ServiceDto dto) {
        if (dto.getSlotDurationMinutes() == null || dto.getSlotDurationMinutes() <= 0 ||
                dto.getCapacity() == null || dto.getCapacity() <= 0) {
            // Validation fonctionnelle de base
            return ResponseEntity.badRequest().build();
        }

        ServiceEntity entity = ServiceMapper.toEntity(dto);
        ServiceEntity saved = repository.save(entity);
        ServiceDto result = ServiceMapper.toDto(saved);

        return ResponseEntity
                .created(URI.create("/services/" + result.getId()))
                .body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceDto> update(@PathVariable Long id, @RequestBody ServiceDto dto) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setName(dto.getName());
                    existing.setCategory(dto.getCategory());
                    existing.setSlotDurationMinutes(dto.getSlotDurationMinutes());
                    existing.setCapacity(dto.getCapacity());
                    ServiceEntity updated = repository.save(existing);
                    return ResponseEntity.ok(ServiceMapper.toDto(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
